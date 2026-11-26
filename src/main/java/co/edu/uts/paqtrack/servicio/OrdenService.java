package co.edu.uts.paqtrack.servicio;

import co.edu.uts.paqtrack.dominio.ReglaNegocioException;
import co.edu.uts.paqtrack.dominio.ReglasOrden;
import co.edu.uts.paqtrack.modelo.EstadoOrden;
import co.edu.uts.paqtrack.modelo.EstadoPaquete;
import co.edu.uts.paqtrack.modelo.Orden;
import co.edu.uts.paqtrack.modelo.Rol;
import co.edu.uts.paqtrack.modelo.Usuario;
import co.edu.uts.paqtrack.repositorio.OrdenRepository;
import co.edu.uts.paqtrack.repositorio.PaqueteRepository;
import co.edu.uts.paqtrack.util.Fechas;
import java.time.Instant;
import java.time.Year;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;

/** HU-05 (registrar orden), HU-06 (buscar ordenes) y HU-09 (cambiar el estado de la orden). */
@Service
public class OrdenService {

    private final OrdenRepository ordenes;
    private final PaqueteRepository paquetes;
    private final ContadorService contadores;
    private final UsuarioActual usuarioActual;
    private final AuditoriaService auditoria;

    public OrdenService(OrdenRepository ordenes, PaqueteRepository paquetes, ContadorService contadores,
                        UsuarioActual usuarioActual, AuditoriaService auditoria) {
        this.ordenes = ordenes;
        this.paquetes = paquetes;
        this.contadores = contadores;
        this.usuarioActual = usuarioActual;
        this.auditoria = auditoria;
    }

    /** REQ-PT-016. Los datos ya vienen validados (REQ-PT-017), asi no se gasta un codigo en vano. */
    public Orden registrar(Orden datos) {
        Usuario creador = usuarioActual.exigirRol(Rol.ADMINISTRADOR, Rol.ASESOR_SERVICIO, Rol.JEFE_OPERACIONES);
        int anio = Year.now(Fechas.ZONA).getValue();
        long consecutivo = contadores.siguiente("orden-" + anio);

        datos.setId(null);
        datos.setCodigo(String.format("ORD-%d-%04d", anio, consecutivo));
        datos.setEstado(EstadoOrden.ABIERTA);
        datos.setCreadoPor(creador.getCorreo());
        datos.setCreadoPorNombre(creador.getNombre());
        datos.setCreadoEn(Instant.now());
        ordenes.save(datos);
        auditoria.registrarActual("Registrar orden", datos.getCodigo(), "ÉXITO");
        return datos;
    }

    /** REQ-PT-018 a REQ-PT-020. */
    public List<Orden> buscar(String codigo, EstadoOrden estado) {
        if (codigo != null && !codigo.isBlank()) {
            return ordenes.findByCodigo(codigo.trim().toUpperCase(Locale.ROOT)).map(List::of).orElse(List.of());
        }
        if (estado != null) {
            return ordenes.findByEstadoOrderByCreadoEnDesc(estado);
        }
        return ordenes.findAllByOrderByCreadoEnDesc();
    }

    public Orden obtener(String codigo) {
        return ordenes.findByCodigo(codigo.trim().toUpperCase(Locale.ROOT))
                .orElseThrow(() -> new NoEncontradoException("No existe la orden " + codigo));
    }

    /** BR-PT-28: cuantos paquetes de la orden no estan ENTREGADO. */
    public long paquetesSinEntregar(String ordenCodigo) {
        return paquetes.countByOrdenCodigoAndEstadoNot(ordenCodigo, EstadoPaquete.ENTREGADO);
    }

    /** HU-09: REQ-PT-030 a REQ-PT-033. */
    public Orden cambiarEstado(String codigo, EstadoOrden nuevo) {
        Usuario usuario = usuarioActual.exigirRol(Rol.ADMINISTRADOR, Rol.JEFE_OPERACIONES);
        Orden orden = obtener(codigo);
        EstadoOrden anterior = orden.getEstado();
        try {
            ReglasOrden.validarCambio(anterior, nuevo, paquetesSinEntregar(orden.getCodigo()));
        } catch (ReglaNegocioException e) {
            auditoria.registrarActual("Cambiar estado de orden", orden.getCodigo() + " (" + anterior + " → " + nuevo + ")",
                    "RECHAZO: " + e.getMessage());
            throw e;
        }
        orden.setEstado(nuevo);
        orden.setEstadoCambiadoPor(usuario.getCorreo());
        orden.setEstadoCambiadoPorNombre(usuario.getNombre());
        orden.setEstadoCambiadoEn(Instant.now());
        ordenes.save(orden);
        auditoria.registrarActual("Cambiar estado de orden", orden.getCodigo() + " (" + anterior + " → " + nuevo + ")",
                "ÉXITO");
        return orden;
    }
}
