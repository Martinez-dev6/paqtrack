package co.edu.uts.paqtrack.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import co.edu.uts.paqtrack.modelo.EstadoOrden;
import co.edu.uts.paqtrack.modelo.Orden;
import co.edu.uts.paqtrack.modelo.Rol;
import co.edu.uts.paqtrack.modelo.Usuario;
import co.edu.uts.paqtrack.repositorio.AuditoriaRepository;
import co.edu.uts.paqtrack.repositorio.BodegaRepository;
import co.edu.uts.paqtrack.repositorio.ContadorRepository;
import co.edu.uts.paqtrack.repositorio.MovimientoRepository;
import co.edu.uts.paqtrack.repositorio.OrdenRepository;
import co.edu.uts.paqtrack.repositorio.PaqueteRepository;
import co.edu.uts.paqtrack.repositorio.TokenContrasenaRepository;
import co.edu.uts.paqtrack.repositorio.UsuarioRepository;
import co.edu.uts.paqtrack.seguridad.ManejadorAccesoDenegado;
import co.edu.uts.paqtrack.seguridad.ManejadorExitoLogin;
import co.edu.uts.paqtrack.seguridad.ManejadorFalloLogin;
import co.edu.uts.paqtrack.seguridad.SeguridadConfig;
import co.edu.uts.paqtrack.util.Fechas;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Reglas de acceso por rol en el servidor (REQ-PT-015 y REQ-PT-052): ocultar el boton no basta.
 * Usa la configuracion de seguridad real y los repositorios JPA simulados; no necesita base de datos.
 */
@WebMvcTest
@Import({SeguridadConfig.class, ManejadorAccesoDenegado.class, ManejadorExitoLogin.class,
        ManejadorFalloLogin.class, Fechas.class})
class SeguridadWebTest {

    private static final String PAQUETE = "/paquetes/ORD-2026-0003-PQ-001";

    @Autowired
    private MockMvc mvc;

    @MockitoBean private UsuarioRepository usuarios;
    @MockitoBean private TokenContrasenaRepository tokens;
    @MockitoBean private AuditoriaRepository auditoria;
    @MockitoBean private OrdenRepository ordenes;
    @MockitoBean private PaqueteRepository paquetes;
    @MockitoBean private MovimientoRepository movimientos;
    @MockitoBean private BodegaRepository bodegas;
    @MockitoBean private ContadorRepository contadores;
    @MockitoBean private co.edu.uts.paqtrack.externo.ApiColombia apiColombia;

    @Test
    @WithMockUser(username = "asesor1@paqtrack.test", roles = "ASESOR_SERVICIO")
    void ac030_2_elAsesorNoCambiaElEstadoDeUnaOrden() throws Exception {
        mvc.perform(post("/ordenes/ORD-2026-0003/estado").param("nuevo", "EN_PROCESO").with(csrf()))
                .andExpect(status().isForbidden())
                .andExpect(forwardedUrl("/acceso-denegado"));
        verify(ordenes, never()).save(any());
        verify(auditoria).registrarActual(eq("Acceso no autorizado"), anyString(), eq("RECHAZO"));
    }

    @Test
    @WithMockUser(username = "jefe1@paqtrack.test", roles = "JEFE_OPERACIONES")
    void ac030_1_elJefeDeOperacionesSiCambiaElEstado() throws Exception {
        Orden orden = new Orden();
        orden.setCodigo("ORD-2026-0003");
        orden.setEstado(EstadoOrden.ABIERTA);
        Usuario jefe = new Usuario();
        jefe.setCorreo("jefe1@paqtrack.test");
        jefe.setNombre("Julia Jefe");
        jefe.setRol(Rol.JEFE_OPERACIONES);
        when(ordenes.findByCodigo("ORD-2026-0003")).thenReturn(Optional.of(orden));
        when(usuarios.findByCorreo("jefe1@paqtrack.test")).thenReturn(Optional.of(jefe));

        mvc.perform(post("/ordenes/ORD-2026-0003/estado").param("nuevo", "EN_PROCESO").with(csrf()))
                .andExpect(status().is3xxRedirection());
        verify(ordenes).save(orden);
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
        verify(movimientos, never()).save(any());
    }

    @Test
    @WithMockUser(username = "bodega1@paqtrack.test", roles = "OPERADOR_BODEGA")
    void ac052_1_elOperadorNoRegistraEntregas() throws Exception {
        mvc.perform(post(PAQUETE + "/movimientos/entrega").param("recibidoPor", "Marta Rincón").with(csrf()))
                .andExpect(status().isForbidden());
        verify(movimientos, never()).save(any());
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
        verify(bodegas, never()).delete(any());
    }

    @Test
    @WithMockUser(username = "admin@paqtrack.test", roles = "ADMINISTRADOR")
    void ac058_1_unaPeticionDirectaDeBorradoDelHistorialSeRechaza() throws Exception {
        mvc.perform(delete(PAQUETE + "/movimientos/1").with(csrf())).andExpect(status().isForbidden());
        mvc.perform(post(PAQUETE + "/movimientos/1/eliminar").with(csrf())).andExpect(status().isForbidden());
        verify(movimientos, never()).delete(any());
    }

    @Test
    void cr002_laPaginaDeAterrizajeEsPublica() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk());
    }

    @Test
    void cr002_elPanelExigeIniciarSesion() throws Exception {
        mvc.perform(get("/inicio")).andExpect(status().is3xxRedirection());
    }
}
