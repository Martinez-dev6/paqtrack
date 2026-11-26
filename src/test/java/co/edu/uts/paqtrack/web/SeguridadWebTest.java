package co.edu.uts.paqtrack.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import co.edu.uts.paqtrack.seguridad.ManejadorAccesoDenegado;
import co.edu.uts.paqtrack.seguridad.ManejadorExitoLogin;
import co.edu.uts.paqtrack.seguridad.ManejadorFalloLogin;
import co.edu.uts.paqtrack.seguridad.SeguridadConfig;
import co.edu.uts.paqtrack.seguridad.UsuarioDetailsService;
import co.edu.uts.paqtrack.servicio.AuditoriaService;
import co.edu.uts.paqtrack.servicio.BodegaService;
import co.edu.uts.paqtrack.servicio.MovimientoService;
import co.edu.uts.paqtrack.servicio.OrdenService;
import co.edu.uts.paqtrack.servicio.PaqueteService;
import co.edu.uts.paqtrack.servicio.RecuperacionService;
import co.edu.uts.paqtrack.servicio.UsuarioActual;
import co.edu.uts.paqtrack.servicio.UsuarioService;
import co.edu.uts.paqtrack.util.Fechas;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Reglas de acceso por rol en el servidor (REQ-PT-015 y REQ-PT-052): ocultar el boton no basta.
 * Usa la configuracion de seguridad real y servicios simulados; no necesita MongoDB.
 */
@WebMvcTest
@Import({SeguridadConfig.class, ManejadorAccesoDenegado.class, ManejadorExitoLogin.class,
        ManejadorFalloLogin.class, Fechas.class})
class SeguridadWebTest {

    private static final String PAQUETE = "/paquetes/ORD-2026-0003-PQ-001";

    @Autowired
    private MockMvc mvc;

    @MockitoBean private OrdenService ordenes;
    @MockitoBean private PaqueteService paquetes;
    @MockitoBean private BodegaService bodegas;
    @MockitoBean private MovimientoService movimientos;
    @MockitoBean private UsuarioService usuarios;
    @MockitoBean private RecuperacionService recuperacion;
    @MockitoBean private UsuarioActual usuarioActual;
    @MockitoBean private AuditoriaService auditoria;
    @MockitoBean private UsuarioDetailsService detalles;

    @Test
    @WithMockUser(username = "asesor1@paqtrack.test", roles = "ASESOR_SERVICIO")
    void ac030_2_elAsesorNoCambiaElEstadoDeUnaOrden() throws Exception {
        mvc.perform(post("/ordenes/ORD-2026-0003/estado").param("nuevo", "EN_PROCESO").with(csrf()))
                .andExpect(status().isForbidden())
                .andExpect(forwardedUrl("/acceso-denegado"));
        verify(ordenes, never()).cambiarEstado(anyString(), any());
        verify(auditoria).registrarActual(eq("Acceso no autorizado"), anyString(), eq("RECHAZO"));
    }

    @Test
    @WithMockUser(username = "jefe1@paqtrack.test", roles = "JEFE_OPERACIONES")
    void ac030_1_elJefeDeOperacionesSiCambiaElEstado() throws Exception {
        co.edu.uts.paqtrack.modelo.Orden orden = new co.edu.uts.paqtrack.modelo.Orden();
        orden.setCodigo("ORD-2026-0003");
        orden.setEstado(co.edu.uts.paqtrack.modelo.EstadoOrden.EN_PROCESO);
        org.mockito.Mockito.when(ordenes.cambiarEstado(anyString(), any())).thenReturn(orden);
        mvc.perform(post("/ordenes/ORD-2026-0003/estado").param("nuevo", "EN_PROCESO").with(csrf()))
                .andExpect(status().is3xxRedirection());
        verify(ordenes).cambiarEstado("ORD-2026-0003", co.edu.uts.paqtrack.modelo.EstadoOrden.EN_PROCESO);
    }

    @Test
    @WithMockUser(username = "mensajero1@paqtrack.test", roles = "MENSAJERO")
    void ac035_2_elMensajeroNoAbreElFormularioDeRegistrarBodega() throws Exception {
        mvc.perform(get("/bodegas/nueva")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "recepcion1@paqtrack.test", roles = "RECEPCIONISTA")
    void ac041_2_elRecepcionistaNoRegistraRecepciones() throws Exception {
        mvc.perform(post(PAQUETE + "/movimientos/recepcion").param("bodega", "BOD-001").with(csrf()))
                .andExpect(status().isForbidden());
        verify(movimientos, never()).registrar(anyString(), any(), any());
    }

    @Test
    @WithMockUser(username = "bodega1@paqtrack.test", roles = "OPERADOR_BODEGA")
    void ac052_1_elOperadorNoRegistraEntregas() throws Exception {
        mvc.perform(post(PAQUETE + "/movimientos/entrega").param("recibidoPor", "Marta Rincón").with(csrf()))
                .andExpect(status().isForbidden());
        verify(movimientos, never()).registrar(anyString(), any(), any());
    }

    @Test
    @WithMockUser(username = "mensajero1@paqtrack.test", roles = "MENSAJERO")
    void ac052_1_elMensajeroNoDespacha() throws Exception {
        mvc.perform(post(PAQUETE + "/movimientos/despacho").with(csrf())).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin@paqtrack.test", roles = "ADMINISTRADOR")
    void ac052_1_elAdministradorNoTraslada() throws Exception {
        mvc.perform(post(PAQUETE + "/movimientos/traslado").param("bodega", "BOD-002").with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "rutas1@paqtrack.test", roles = "COORDINADOR_RUTAS")
    void ac052_1_elCoordinadorDeRutasNoRecibe() throws Exception {
        mvc.perform(post(PAQUETE + "/movimientos/recepcion").param("bodega", "BOD-001").with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "consultor1@paqtrack.test", roles = "CONSULTOR")
    void ac059_2_elConsultorNoVeElHistorial() throws Exception {
        mvc.perform(get(PAQUETE)).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin@paqtrack.test", roles = "ADMINISTRADOR")
    void ac040_1_unaPeticionDirectaDeBorradoDeBodegaSeRechaza() throws Exception {
        mvc.perform(delete("/bodegas/BOD-002").with(csrf())).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin@paqtrack.test", roles = "ADMINISTRADOR")
    void ac058_1_unaPeticionDirectaDeBorradoDelHistorialSeRechaza() throws Exception {
        mvc.perform(delete(PAQUETE + "/movimientos/1").with(csrf())).andExpect(status().isForbidden());
        mvc.perform(post(PAQUETE + "/movimientos/1/eliminar").with(csrf())).andExpect(status().isForbidden());
    }
}
