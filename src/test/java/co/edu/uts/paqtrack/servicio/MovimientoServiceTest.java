package co.edu.uts.paqtrack.servicio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import co.edu.uts.paqtrack.dominio.ReglaNegocioException;
import co.edu.uts.paqtrack.modelo.Bodega;
import co.edu.uts.paqtrack.modelo.EstadoOrden;
import co.edu.uts.paqtrack.modelo.EstadoPaquete;
import co.edu.uts.paqtrack.modelo.Movimiento;
import co.edu.uts.paqtrack.modelo.Orden;
import co.edu.uts.paqtrack.modelo.Paquete;
import co.edu.uts.paqtrack.modelo.Rol;
import co.edu.uts.paqtrack.modelo.TipoBodega;
import co.edu.uts.paqtrack.modelo.TipoMovimiento;
import co.edu.uts.paqtrack.modelo.TipoPaquete;
import co.edu.uts.paqtrack.modelo.Usuario;
import co.edu.uts.paqtrack.repositorio.MovimientoRepository;
import co.edu.uts.paqtrack.repositorio.PaqueteRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.security.access.AccessDeniedException;

/** HU-11 y HU-12 a nivel de servicio, con los repositorios simulados (sin MongoDB). */
class MovimientoServiceTest {

    private static final String CODIGO = "ORD-2026-0003-PQ-001";

    private final PaqueteRepository paquetes = mock(PaqueteRepository.class);
    private final MovimientoRepository movimientos = mock(MovimientoRepository.class);
    private final PaqueteService paqueteService = mock(PaqueteService.class);
    private final OrdenService ordenes = mock(OrdenService.class);
    private final BodegaService bodegas = mock(BodegaService.class);
    private final UsuarioActual usuarioActual = mock(UsuarioActual.class);
    private final AuditoriaService auditoria = mock(AuditoriaService.class);
    private final MovimientoService servicio = new MovimientoService(paquetes, movimientos, paqueteService, ordenes,
            bodegas, usuarioActual, auditoria);

    private Paquete paquete;

    @BeforeEach
    void preparar() {
        paquete = new Paquete();
        paquete.setCodigo(CODIGO);
        paquete.setOrdenCodigo("ORD-2026-0003");
        paquete.setTipo(TipoPaquete.CAJA);
        paquete.setVersion(3L);
        paquete.setEstado(EstadoPaquete.EN_BODEGA);
        paquete.setBodegaCodigo("BOD-001");
        paquete.setUbicacionInterna("Zona de recepción");
        when(paqueteService.obtener(CODIGO)).thenReturn(paquete);

        Orden orden = new Orden();
        orden.setCodigo("ORD-2026-0003");
        orden.setEstado(EstadoOrden.EN_PROCESO);
        when(ordenes.obtener("ORD-2026-0003")).thenReturn(orden);

        when(bodegas.buscar("BOD-001")).thenReturn(Optional.of(bodega("BOD-001", "Bodega Central", "Bucaramanga")));
        when(bodegas.buscar("BOD-002")).thenReturn(Optional.of(bodega("BOD-002", "Bodega Norte", "Cúcuta")));
        when(movimientos.countByPaqueteCodigo(CODIGO)).thenReturn(2L);
        when(usuarioActual.exigir()).thenReturn(usuario("bodega1@paqtrack.test", Rol.OPERADOR_BODEGA));
    }

    private static Bodega bodega(String codigo, String nombre, String ciudad) {
        Bodega b = new Bodega();
        b.setCodigo(codigo);
        b.setNombre(nombre);
        b.setCiudad(ciudad);
        b.setTipo(TipoBodega.BODEGA);
        b.setActiva(true);
        return b;
    }

    private static Usuario usuario(String correo, Rol rol) {
        Usuario u = new Usuario();
        u.setCorreo(correo);
        u.setNombre("Usuario de prueba");
        u.setRol(rol);
        return u;
    }

    private Movimiento movimientoInsertado() {
        ArgumentCaptor<Movimiento> captor = ArgumentCaptor.forClass(Movimiento.class);
        verify(movimientos).insertar(captor.capture());
        return captor.getValue();
    }

    @Test
    void ac045_2_elTrasladoGuardaTodosLosDatosDelMovimiento() {
        servicio.registrar(CODIGO, TipoMovimiento.TRASLADO,
                new MovimientoService.Datos(3L, "BOD-002", null, null, "Sale en el camión de las 14:00"));

        Movimiento m = movimientoInsertado();
        assertThat(m.getTipo()).isEqualTo(TipoMovimiento.TRASLADO);
        assertThat(m.getEstadoAnterior()).isEqualTo(EstadoPaquete.EN_BODEGA);
        assertThat(m.getEstadoNuevo()).isEqualTo(EstadoPaquete.EN_TRASLADO);
        assertThat(m.getOrigen()).startsWith("BOD-001");
        assertThat(m.getDestino()).startsWith("BOD-002");
        assertThat(m.getUsuario()).isEqualTo("bodega1@paqtrack.test");
        assertThat(m.getRol()).isEqualTo(Rol.OPERADOR_BODEGA);
        assertThat(m.getFechaHora()).isNotNull();
        assertThat(m.getObservacion()).isEqualTo("Sale en el camión de las 14:00");
        assertThat(m.getSecuencia()).isEqualTo(3);
        verify(auditoria).registrarActual("Registrar movimiento TRASLADO", CODIGO, "ÉXITO");
    }

    @Test
    void ac047_1_elTrasladoDejaElPaqueteEnTrasladoHaciaElDestino() {
        Paquete p = servicio.registrar(CODIGO, TipoMovimiento.TRASLADO,
                new MovimientoService.Datos(3L, "BOD-002", null, null, null));
        assertThat(p.getEstado()).isEqualTo(EstadoPaquete.EN_TRASLADO);
        assertThat(p.getUbicacion()).isEqualTo("En traslado hacia BOD-002");
        assertThat(p.getBodegaDestinoCodigo()).isEqualTo("BOD-002");
    }

    @Test
    void ac046_1_almacenamientoCambiaLaUbicacionDentroDeLaMismaBodega() {
        Paquete p = servicio.registrar(CODIGO, TipoMovimiento.ALMACENAMIENTO,
                new MovimientoService.Datos(3L, null, "Estante A-03", null, null));
        assertThat(p.getEstado()).isEqualTo(EstadoPaquete.EN_BODEGA);
        assertThat(p.getBodegaCodigo()).isEqualTo("BOD-001");
        assertThat(p.getUbicacionInterna()).isEqualTo("Estante A-03");
        Movimiento m = movimientoInsertado();
        assertThat(m.getOrigen()).isEqualTo("BOD-001 · Zona de recepción");
        assertThat(m.getDestino()).isEqualTo("BOD-001 · Estante A-03");
    }

    @Test
    void ac048_1_despachoARuta() {
        Paquete p = servicio.registrar(CODIGO, TipoMovimiento.DESPACHO,
                new MovimientoService.Datos(3L, null, null, null, null));
        assertThat(p.getEstado()).isEqualTo(EstadoPaquete.EN_RUTA);
        assertThat(p.getUbicacion()).isEqualTo("En ruta");
        assertThat(movimientoInsertado().getDestino()).isEqualTo("Ruta");
    }

    @Test
    void ac049_1_entregaAlDestinatario() {
        paquete.setEstado(EstadoPaquete.EN_RUTA);
        when(usuarioActual.exigir()).thenReturn(usuario("mensajero1@paqtrack.test", Rol.MENSAJERO));
        Paquete p = servicio.registrar(CODIGO, TipoMovimiento.ENTREGA,
                new MovimientoService.Datos(3L, null, null, "Marta Rincón", null));
        assertThat(p.getEstado()).isEqualTo(EstadoPaquete.ENTREGADO);
        assertThat(p.getUbicacion()).isEqualTo("Entregado a Marta Rincón");
        assertThat(movimientoInsertado().getRecibidoPor()).isEqualTo("Marta Rincón");
    }

    @Test
    void ac041_1_recepcionDesdeElMostrador() {
        paquete.setEstado(EstadoPaquete.REGISTRADO);
        paquete.setBodegaCodigo(null);
        paquete.setUbicacionInterna(null);
        Paquete p = servicio.registrar(CODIGO, TipoMovimiento.RECEPCION,
                new MovimientoService.Datos(3L, "BOD-001", null, null, null));
        assertThat(p.getEstado()).isEqualTo(EstadoPaquete.EN_BODEGA);
        assertThat(p.getBodegaCodigo()).isEqualTo("BOD-001");
        assertThat(p.getUbicacionInterna()).isEqualTo("Zona de recepción");
        Movimiento m = movimientoInsertado();
        assertThat(m.getOrigen()).isEqualTo("Mostrador");
        assertThat(m.getDestino()).startsWith("BOD-001");
    }

    @Test
    void ac053_1_unMovimientoSobreUnaVersionVieja_seRechaza() {
        assertThatThrownBy(() -> servicio.registrar(CODIGO, TipoMovimiento.TRASLADO,
                new MovimientoService.Datos(2L, "BOD-002", null, null, null)))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessage(MovimientoService.MENSAJE_CONCURRENCIA);
        verify(paquetes, never()).save(any());
        verify(movimientos, never()).insertar(any());
    }

    @Test
    void ac053_1_dosMovimientosExactamenteAlMismoTiempo_elSegundoSeRechaza() {
        when(paquetes.save(any())).thenThrow(new OptimisticLockingFailureException("versión cambió"));
        assertThatThrownBy(() -> servicio.registrar(CODIGO, TipoMovimiento.DESPACHO,
                new MovimientoService.Datos(3L, null, null, null, null)))
                .hasMessage(MovimientoService.MENSAJE_CONCURRENCIA);
        verify(movimientos, never()).insertar(any());
    }

    @Test
    void ac052_1_elAdministradorNoRegistraMovimientos() {
        when(usuarioActual.exigir()).thenReturn(usuario("admin@paqtrack.test", Rol.ADMINISTRADOR));
        assertThatThrownBy(() -> servicio.registrar(CODIGO, TipoMovimiento.TRASLADO,
                new MovimientoService.Datos(3L, "BOD-002", null, null, null)))
                .isInstanceOf(AccessDeniedException.class);
        verify(paquetes, never()).save(any());
    }

    @Test
    void ac061_1_unMovimientoRechazadoQuedaEnLaAuditoria() {
        paquete.setEstado(EstadoPaquete.EN_RUTA);
        assertThatThrownBy(() -> servicio.registrar(CODIGO, TipoMovimiento.TRASLADO,
                new MovimientoService.Datos(3L, "BOD-002", null, null, null)))
                .hasMessage("Movimiento no permitido: el paquete está EN_RUTA");
        verify(auditoria).registrarActual("Registrar movimiento TRASLADO", CODIGO,
                "RECHAZO: Movimiento no permitido: el paquete está EN_RUTA");
        verify(movimientos, never()).insertar(any());
    }

    @Test
    void ac050_1_unRechazoNoCambiaElPaquete() {
        paquete.setEstado(EstadoPaquete.REGISTRADO);
        assertThatThrownBy(() -> servicio.registrar(CODIGO, TipoMovimiento.DESPACHO,
                new MovimientoService.Datos(3L, null, null, null, null)))
                .hasMessage("Movimiento no permitido: el paquete está REGISTRADO");
        assertThat(paquete.getEstado()).isEqualTo(EstadoPaquete.REGISTRADO);
        verify(paquetes, never()).save(any());
        verify(auditoria, never()).registrarActual(anyString(), anyString(), eq("ÉXITO"));
    }
}
