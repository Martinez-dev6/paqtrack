package co.edu.uts.paqtrack.servicio;

import co.edu.uts.paqtrack.dominio.ReglaNegocioException;
import co.edu.uts.paqtrack.dominio.ReglasMovimiento;
import co.edu.uts.paqtrack.dominio.SolicitudMovimiento;
import co.edu.uts.paqtrack.modelo.Bodega;
import co.edu.uts.paqtrack.modelo.EstadoPaquete;
import co.edu.uts.paqtrack.modelo.Movimiento;
import co.edu.uts.paqtrack.modelo.Orden;
import co.edu.uts.paqtrack.modelo.Paquete;
import co.edu.uts.paqtrack.modelo.TipoMovimiento;
import co.edu.uts.paqtrack.modelo.Usuario;
import co.edu.uts.paqtrack.repositorio.MovimientoRepository;
import co.edu.uts.paqtrack.repositorio.PaqueteRepository;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

/** HU-11 y HU-12: registra los movimientos del paquete aplicando la maquina de estados (ReglasMovimiento). */
@Service
public class MovimientoService {

    /** REQ-PT-053. */
    public static final String MENSAJE_CONCURRENCIA =
            "El paquete cambió mientras registrabas el movimiento; revisa su estado e inténtalo de nuevo";

    private final PaqueteRepository paquetes;
    private final MovimientoRepository movimientos;
    private final PaqueteService paqueteService;
    private final OrdenService ordenes;
    private final BodegaService bodegas;
    private final UsuarioActual usuarioActual;
    private final AuditoriaService auditoria;

    public MovimientoService(PaqueteRepository paquetes, MovimientoRepository movimientos,
                             PaqueteService paqueteService, OrdenService ordenes, BodegaService bodegas,
                             UsuarioActual usuarioActual, AuditoriaService auditoria) {
        this.paquetes = paquetes;
        this.movimientos = movimientos;
        this.paqueteService = paqueteService;
        this.ordenes = ordenes;
        this.bodegas = bodegas;
        this.usuarioActual = usuarioActual;
        this.auditoria = auditoria;
    }

    /** Datos que llegan del formulario de movimiento. */
    public record Datos(Long versionVista, String bodegaCodigo, String ubicacionNueva, String recibidoPor,
                        String observacion) {
    }

    /** REQ-PT-044: acciones que la ficha ofrece al usuario actual. */
    public List<TipoMovimiento> permitidos(Paquete paquete, Orden orden) {
        return usuarioActual.obtener()
                .map(u -> ReglasMovimiento.permitidos(paquete.getEstado(), orden.getEstado(), u.getRol()))
                .orElse(List.of());
    }

    /** REQ-PT-041 a REQ-PT-054. Devuelve el paquete actualizado. */
    public Paquete registrar(String paqueteCodigo, TipoMovimiento tipo, Datos datos) {
        Usuario usuario = usuarioActual.exigir();
        // REQ-PT-052: el rol se vuelve a revisar aqui aunque SeguridadConfig ya filtre la URL.
        if (tipo == null || tipo == TipoMovimiento.REGISTRO || !ReglasMovimiento.rolAutorizado(tipo, usuario.getRol())) {
            throw new AccessDeniedException("Acceso no autorizado");
        }
        Paquete p = paqueteService.obtener(paqueteCodigo);
        String accion = "Registrar movimiento " + tipo;
        try {
            // REQ-PT-053: el usuario vio otra version del paquete (alguien lo movio despues).
            if (datos.versionVista() != null && !Objects.equals(datos.versionVista(), p.getVersion())) {
                throw new ReglaNegocioException(MENSAJE_CONCURRENCIA);
            }
            Orden orden = ordenes.obtener(p.getOrdenCodigo());
            Optional<Bodega> elegida = bodegas.buscar(datos.bodegaCodigo());
            if (datos.bodegaCodigo() != null && !datos.bodegaCodigo().isBlank() && elegida.isEmpty()) {
                throw new ReglaNegocioException("No existe la bodega " + datos.bodegaCodigo());
            }

            SolicitudMovimiento solicitud = SolicitudMovimiento.de(tipo, usuario.getRol(), p.getEstado())
                    .ordenEn(orden.getEstado())
                    .paqueteEn(p.getBodegaCodigo(), p.getUbicacionInterna())
                    .enTrasladoHacia(p.getBodegaDestinoCodigo())
                    .bodegaElegida(elegida.map(Bodega::getCodigo).orElse(null),
                            elegida.map(Bodega::isActiva).orElse(false))
                    .ubicacionNueva(datos.ubicacionNueva())
                    .recibidoPor(datos.recibidoPor())
                    .observacion(datos.observacion());
            EstadoPaquete nuevo = ReglasMovimiento.validar(solicitud);

            Movimiento m = new Movimiento();
            m.setTipo(tipo);
            m.setEstadoAnterior(p.getEstado());
            m.setEstadoNuevo(nuevo);
            aplicar(p, m, tipo, elegida.orElse(null), datos);
            p.setEstado(nuevo);
            try {
                paquetes.save(p);
            } catch (OptimisticLockingFailureException e) {
                // Dos movimientos del mismo paquete exactamente al mismo tiempo: gana el primero.
                throw new ReglaNegocioException(MENSAJE_CONCURRENCIA);
            }

            m.setPaqueteCodigo(p.getCodigo());
            m.setOrdenCodigo(p.getOrdenCodigo());
            m.setSecuencia((int) movimientos.countByPaqueteCodigo(p.getCodigo()) + 1);
            m.setUsuario(usuario.getCorreo());
            m.setUsuarioNombre(usuario.getNombre());
            m.setRol(usuario.getRol());
            m.setFechaHora(Instant.now());
            String observacion = datos.observacion() == null ? "" : datos.observacion().trim();
            m.setObservacion(observacion.isEmpty() ? null : observacion);
            try {
                movimientos.insertar(m);
            } catch (DuplicateKeyException e) {
                throw new ReglaNegocioException(MENSAJE_CONCURRENCIA);
            }
            auditoria.registrarActual(accion, p.getCodigo(), "ÉXITO");
            return p;
        } catch (ReglaNegocioException e) {
            // REQ-PT-061: los rechazos tambien quedan en la auditoria.
            auditoria.registrarActual(accion, p.getCodigo(), "RECHAZO: " + e.getMessage());
            throw e;
        }
    }

    /** Calcula origen, destino y la nueva ubicacion del paquete segun el movimiento. */
    private void aplicar(Paquete p, Movimiento m, TipoMovimiento tipo, Bodega elegida, Datos datos) {
        String bodegaActual = descripcion(p.getBodegaCodigo());
        switch (tipo) {
            case RECEPCION -> {
                m.setOrigen(p.getEstado() == EstadoPaquete.REGISTRADO ? ReglasMovimiento.ORIGEN_MOSTRADOR : bodegaActual);
                m.setDestino(elegida.getDescripcionCorta());
                p.setBodegaCodigo(elegida.getCodigo());
                p.setBodegaDestinoCodigo(null);
                p.setUbicacionInterna(ReglasMovimiento.UBICACION_RECEPCION);
                p.setUbicacion(elegida.getDescripcionCorta() + " · " + ReglasMovimiento.UBICACION_RECEPCION);
            }
            case ALMACENAMIENTO -> {
                String nueva = datos.ubicacionNueva().trim();
                m.setOrigen(p.getBodegaCodigo() + " · " + p.getUbicacionInterna());
                m.setDestino(p.getBodegaCodigo() + " · " + nueva);
                p.setUbicacionInterna(nueva);
                p.setUbicacion(bodegaActual + " · " + nueva);
            }
            case TRASLADO -> {
                m.setOrigen(bodegaActual);
                m.setDestino(elegida.getDescripcionCorta());
                p.setBodegaDestinoCodigo(elegida.getCodigo());
                p.setUbicacionInterna(null);
                p.setUbicacion("En traslado hacia " + elegida.getCodigo());
            }
            case DESPACHO -> {
                m.setOrigen(bodegaActual);
                m.setDestino(ReglasMovimiento.DESTINO_RUTA);
                p.setUbicacionInterna(null);
                p.setUbicacion("En ruta");
            }
            case ENTREGA -> {
                String nombre = datos.recibidoPor().trim();
                m.setOrigen(ReglasMovimiento.DESTINO_RUTA);
                m.setDestino("Destinatario");
                m.setRecibidoPor(nombre);
                p.setRecibidoPor(nombre);
                p.setUbicacion("Entregado a " + nombre);
            }
            default -> throw new AccessDeniedException("Acceso no autorizado");
        }
    }

    private String descripcion(String bodegaCodigo) {
        return bodegas.buscar(bodegaCodigo).map(Bodega::getDescripcionCorta).orElse(bodegaCodigo);
    }
}
