package co.edu.uts.paqtrack.web;

import co.edu.uts.paqtrack.dominio.ReglaNegocioException;
import co.edu.uts.paqtrack.dominio.ReglasMovimiento;
import co.edu.uts.paqtrack.dominio.SolicitudMovimiento;
import co.edu.uts.paqtrack.modelo.Bodega;
import co.edu.uts.paqtrack.modelo.EstadoPaquete;
import co.edu.uts.paqtrack.modelo.Movimiento;
import co.edu.uts.paqtrack.modelo.Paquete;
import co.edu.uts.paqtrack.modelo.TipoMovimiento;
import co.edu.uts.paqtrack.modelo.Usuario;
import co.edu.uts.paqtrack.repositorio.AuditoriaRepository;
import co.edu.uts.paqtrack.repositorio.BodegaRepository;
import co.edu.uts.paqtrack.repositorio.MovimientoRepository;
import co.edu.uts.paqtrack.repositorio.PaqueteRepository;
import co.edu.uts.paqtrack.repositorio.UsuarioRepository;
import co.edu.uts.paqtrack.util.Sesion;
import java.time.Instant;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * HU-11 y HU-12: registra los movimientos del paquete aplicando la maquina de estados (ReglasMovimiento).
 * SeguridadConfig filtra por rol: ENTREGA solo el Mensajero, el resto el Operador de bodega.
 */
@Controller
public class MovimientoController {

    /** REQ-PT-053. */
    public static final String MENSAJE_CONCURRENCIA =
            "El paquete cambió mientras registrabas el movimiento; revisa su estado e inténtalo de nuevo";

    private final PaqueteRepository paquetes;
    private final MovimientoRepository movimientos;
    private final BodegaRepository bodegas;
    private final UsuarioRepository usuarios;
    private final AuditoriaRepository auditoria;

    public MovimientoController(PaqueteRepository paquetes, MovimientoRepository movimientos,
                                BodegaRepository bodegas, UsuarioRepository usuarios, AuditoriaRepository auditoria) {
        this.paquetes = paquetes;
        this.movimientos = movimientos;
        this.bodegas = bodegas;
        this.usuarios = usuarios;
        this.auditoria = auditoria;
    }

    /** REQ-PT-041 a REQ-PT-054. */
    @PostMapping("/paquetes/{codigo}/movimientos/{ruta}")
    @Transactional
    public String registrar(@PathVariable String codigo, @PathVariable String ruta,
                            @RequestParam(required = false) Long version,
                            @RequestParam(required = false) String bodega,
                            @RequestParam(required = false) String ubicacion,
                            @RequestParam(required = false) String recibidoPor,
                            @RequestParam(required = false) String observacion,
                            RedirectAttributes redireccion) {
        TipoMovimiento tipo = TipoMovimiento.desdeRuta(ruta);
        Usuario usuario = Sesion.correo().flatMap(usuarios::findByCorreo)
                .orElseThrow(() -> new AccessDeniedException("Acceso no autorizado"));
        // REQ-PT-052: el rol se vuelve a revisar aqui aunque SeguridadConfig ya filtre la URL.
        if (tipo == null || !ReglasMovimiento.rolAutorizado(tipo, usuario.getRol())) {
            throw new AccessDeniedException("Acceso no autorizado");
        }
        // REQ-PT-053: se bloquea la fila del paquete; un segundo movimiento simultaneo espera su turno.
        Paquete p = paquetes.bloquearPorCodigo(codigo.trim().toUpperCase(Locale.ROOT))
                .orElseThrow(() -> new NoEncontradoException("No existe el paquete " + codigo));
        String accion = "Registrar movimiento " + tipo;
        try {
            // El usuario vio otra version del paquete: alguien lo movio despues.
            if (version != null && !Objects.equals(version, p.getVersion())) {
                throw new ReglaNegocioException(MENSAJE_CONCURRENCIA);
            }
            Optional<Bodega> elegida = (bodega == null || bodega.isBlank()) ? Optional.empty()
                    : bodegas.findByCodigo(bodega.trim().toUpperCase(Locale.ROOT));
            if (bodega != null && !bodega.isBlank() && elegida.isEmpty()) {
                throw new ReglaNegocioException("No existe la bodega " + bodega);
            }
            SolicitudMovimiento solicitud = SolicitudMovimiento.de(tipo, usuario.getRol(), p.getEstado())
                    .ordenEn(p.getOrden().getEstado())
                    .paqueteEn(p.getBodegaCodigo(), p.getUbicacionInterna())
                    .enTrasladoHacia(p.getBodegaDestinoCodigo())
                    .bodegaElegida(elegida.map(Bodega::getCodigo).orElse(null),
                            elegida.map(Bodega::isActiva).orElse(false))
                    .ubicacionNueva(ubicacion)
                    .recibidoPor(recibidoPor)
                    .observacion(observacion);
            EstadoPaquete nuevo = ReglasMovimiento.validar(solicitud);

            Movimiento m = new Movimiento();
            m.setTipo(tipo);
            m.setEstadoAnterior(p.getEstado());
            m.setEstadoNuevo(nuevo);
            aplicar(p, m, tipo, elegida.orElse(null), ubicacion, recibidoPor);
            p.setEstado(nuevo);
            paquetes.save(p);

            m.setPaquete(p);
            m.setSecuencia((int) movimientos.countByPaquete_Codigo(p.getCodigo()) + 1);
            m.setUsuario(usuario.getCorreo());
            m.setUsuarioNombre(usuario.getNombre());
            m.setRol(usuario.getRol());
            m.setFechaHora(Instant.now());
            String obs = observacion == null ? "" : observacion.trim();
            m.setObservacion(obs.isEmpty() ? null : obs);
            movimientos.save(m);

            auditoria.registrarActual(accion, p.getCodigo(), "ÉXITO");
            redireccion.addFlashAttribute("ok", "Movimiento " + tipo.getEtiqueta() + " registrado. El paquete quedó "
                    + nuevo + ".");
        } catch (ReglaNegocioException e) {
            // REQ-PT-061: los rechazos tambien quedan en la auditoria; el paquete no cambia.
            auditoria.registrarActual(accion, p.getCodigo(), "RECHAZO: " + e.getMessage());
            redireccion.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/paquetes/" + p.getCodigo();
    }

    /** Calcula origen, destino y la nueva ubicacion del paquete segun el movimiento. */
    private void aplicar(Paquete p, Movimiento m, TipoMovimiento tipo, Bodega elegida,
                         String ubicacionNueva, String recibidoPor) {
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
                String nueva = ubicacionNueva.trim();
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
                String nombre = recibidoPor.trim();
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
        if (bodegaCodigo == null) {
            return null;
        }
        return bodegas.findByCodigo(bodegaCodigo).map(Bodega::getDescripcionCorta).orElse(bodegaCodigo);
    }
}
