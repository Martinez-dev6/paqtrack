package co.edu.uts.paqtrack.servicio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import co.edu.uts.paqtrack.modelo.EstadoOrden;
import co.edu.uts.paqtrack.modelo.EstadoPaquete;
import co.edu.uts.paqtrack.modelo.Orden;
import co.edu.uts.paqtrack.modelo.Rol;
import co.edu.uts.paqtrack.modelo.Usuario;
import co.edu.uts.paqtrack.repositorio.OrdenRepository;
import co.edu.uts.paqtrack.repositorio.PaqueteRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** HU-09 a nivel de servicio, con los repositorios simulados (sin MongoDB). */
class OrdenServiceTest {

    private final OrdenRepository ordenes = mock(OrdenRepository.class);
    private final PaqueteRepository paquetes = mock(PaqueteRepository.class);
    private final ContadorService contadores = mock(ContadorService.class);
    private final UsuarioActual usuarioActual = mock(UsuarioActual.class);
    private final AuditoriaService auditoria = mock(AuditoriaService.class);
    private final OrdenService servicio = new OrdenService(ordenes, paquetes, contadores, usuarioActual, auditoria);

    private Orden orden;

    @BeforeEach
    void preparar() {
        Usuario jefe = new Usuario();
        jefe.setCorreo("jefe1@paqtrack.test");
        jefe.setNombre("Julia Jefe");
        jefe.setRol(Rol.JEFE_OPERACIONES);
        when(usuarioActual.exigirRol(any(Rol[].class))).thenReturn(jefe);

        orden = new Orden();
        orden.setCodigo("ORD-2026-0003");
        orden.setEstado(EstadoOrden.ABIERTA);
        when(ordenes.findByCodigo("ORD-2026-0003")).thenReturn(Optional.of(orden));
    }

    @Test
    void ac030_1_ponerUnaOrdenEnProceso() {
        servicio.cambiarEstado("ORD-2026-0003", EstadoOrden.EN_PROCESO);

        assertThat(orden.getEstado()).isEqualTo(EstadoOrden.EN_PROCESO);
        assertThat(orden.getEstadoCambiadoPor()).isEqualTo("jefe1@paqtrack.test");
        assertThat(orden.getEstadoCambiadoEn()).isNotNull();
        verify(ordenes).save(orden);
        verify(auditoria).registrarActual("Cambiar estado de orden", "ORD-2026-0003 (ABIERTA → EN_PROCESO)", "ÉXITO");
    }

    @Test
    void ac032_1_noSeCierraConPaquetesSinEntregar() {
        orden.setEstado(EstadoOrden.EN_PROCESO);
        when(paquetes.countByOrdenCodigoAndEstadoNot("ORD-2026-0003", EstadoPaquete.ENTREGADO)).thenReturn(1L);

        assertThatThrownBy(() -> servicio.cambiarEstado("ORD-2026-0003", EstadoOrden.CERRADA))
                .hasMessage("La orden tiene 1 paquete(s) sin entregar");
        assertThat(orden.getEstado()).isEqualTo(EstadoOrden.EN_PROCESO);
        verify(ordenes, never()).save(any());
    }

    @Test
    void ac032_1_seCierraCuandoTodosEstanEntregados() {
        orden.setEstado(EstadoOrden.EN_PROCESO);
        when(paquetes.countByOrdenCodigoAndEstadoNot("ORD-2026-0003", EstadoPaquete.ENTREGADO)).thenReturn(0L);
        servicio.cambiarEstado("ORD-2026-0003", EstadoOrden.CERRADA);
        assertThat(orden.getEstado()).isEqualTo(EstadoOrden.CERRADA);
    }

    @Test
    void ac031_1_unaOrdenCerradaNoCambiaDeEstado() {
        orden.setEstado(EstadoOrden.CERRADA);
        assertThatThrownBy(() -> servicio.cambiarEstado("ORD-2026-0003", EstadoOrden.EN_PROCESO))
                .hasMessage("Cambio de estado no permitido: la orden está CERRADA");
        verify(ordenes, never()).save(any());
    }
}
