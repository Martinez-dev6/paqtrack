package co.edu.uts.paqtrack.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import co.edu.uts.paqtrack.externo.ApiColombia;
import co.edu.uts.paqtrack.modelo.Bodega;
import co.edu.uts.paqtrack.modelo.EstadoOrden;
import co.edu.uts.paqtrack.modelo.EstadoPaquete;
import co.edu.uts.paqtrack.modelo.Movimiento;
import co.edu.uts.paqtrack.modelo.Orden;
import co.edu.uts.paqtrack.modelo.Paquete;
import co.edu.uts.paqtrack.modelo.TipoMovimiento;
import co.edu.uts.paqtrack.repositorio.AuditoriaRepository;
import co.edu.uts.paqtrack.repositorio.BodegaRepository;
import co.edu.uts.paqtrack.repositorio.MovimientoRepository;
import co.edu.uts.paqtrack.repositorio.OrdenRepository;
import co.edu.uts.paqtrack.repositorio.PaqueteRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

/**
 * Prueba de integracion: controladores + repositorios JPA reales sobre una base H2 en memoria
 * (modo PostgreSQL). Recorre el flujo del Sprint 2 con los usuarios de prueba que crea DatosIniciales.
 * Cada prueba crea su propia orden, asi no dependen unas de otras.
 */
@SpringBootTest
@AutoConfigureMockMvc
class FlujoPaqueteIntegracionTest {

    private static final RequestPostProcessor ASESOR = user("asesor1@paqtrack.test").roles("ASESOR_SERVICIO");
    private static final RequestPostProcessor BODEGA = user("bodega1@paqtrack.test").roles("OPERADOR_BODEGA");
    private static final RequestPostProcessor MENSAJERO = user("mensajero1@paqtrack.test").roles("MENSAJERO");
    private static final RequestPostProcessor JEFE = user("jefe1@paqtrack.test").roles("JEFE_OPERACIONES");

    @Autowired private MockMvc mvc;
    @Autowired private OrdenRepository ordenes;
    @Autowired private PaqueteRepository paquetes;
    @Autowired private MovimientoRepository movimientos;
    @Autowired private BodegaRepository bodegas;
    @Autowired private AuditoriaRepository auditoria;
    /** CR-003: sin configurar devuelve lista vacia, que es el caso de API Colombia caida (REQ-PT-067). */
    @MockitoBean private ApiColombia apiColombia;

    /** Crea una orden con un paquete FRAGIL como el Asesor y devuelve el codigo del paquete. */
    private String crearOrdenConPaquete() throws Exception {
        long antes = ordenes.count();
        mvc.perform(post("/ordenes/nueva").with(ASESOR).with(csrf())
                        .param("remitenteNombre", "Pedro Páez").param("remitenteTelefono", "3001234567")
                        .param("destinatarioNombre", "Marta Rincón").param("destinatarioTelefono", "3109876543")
                        .param("destinatarioDireccion", "Calle 10 # 20-30").param("destinatarioCiudad", "Cúcuta"))
                .andExpect(status().is3xxRedirection());
        assertThat(ordenes.count()).isEqualTo(antes + 1);
        Orden orden = ordenes.findAllByOrderByCreadoEnDesc().get(0);
        assertThat(orden.getEstado()).isEqualTo(EstadoOrden.ABIERTA);
        assertThat(orden.getCodigo()).matches("ORD-\\d{4}-\\d{4}");

        mvc.perform(post("/ordenes/" + orden.getCodigo() + "/paquetes/nuevo").with(ASESOR).with(csrf())
                        .param("tipo", "FRAGIL").param("descripcion", "Juego de vasos de vidrio")
                        .param("pesoKg", "2.5").param("valorDeclarado", "150000")
                        .param("fechaRecepcion", LocalDateTime.now().minusHours(1).withNano(0).toString().substring(0, 16)))
                .andExpect(status().is3xxRedirection());
        return orden.getCodigo() + "-PQ-001";
    }

    private MockHttpServletRequestBuilder mover(String paquete, String ruta, RequestPostProcessor quien) {
        return post("/paquetes/" + paquete + "/movimientos/" + ruta).with(quien).with(csrf());
    }

    private Paquete paquete(String codigo) {
        return paquetes.findByCodigo(codigo).orElseThrow();
    }

    @Test
    void ac045_1_flujoCompletoDelPaqueteYCierreDeLaOrden() throws Exception {
        String pq = crearOrdenConPaquete();
        String orden = pq.substring(0, 13);
        // AC-056.1: el historial empieza con el REGISTRO en el Mostrador.
        assertThat(movimientos.findByPaquete_CodigoOrderBySecuenciaAsc(pq))
                .extracting(Movimiento::getTipo).containsExactly(TipoMovimiento.REGISTRO);

        mvc.perform(mover(pq, "recepcion", BODEGA).param("bodega", "BOD-001")).andExpect(flash().attributeExists("ok"));
        assertThat(paquete(pq).getEstado()).isEqualTo(EstadoPaquete.EN_BODEGA);
        assertThat(paquete(pq).getUbicacionInterna()).isEqualTo("Zona de recepción");

        // AC-054.1: la nueva ubicacion debe ser distinta de la actual.
        mvc.perform(mover(pq, "almacenamiento", BODEGA).param("ubicacion", "zona de recepción"))
                .andExpect(flash().attribute("error", "La nueva ubicación debe ser distinta de la actual"));
        mvc.perform(mover(pq, "almacenamiento", BODEGA).param("ubicacion", "Estante A-03"))
                .andExpect(flash().attributeExists("ok"));

        mvc.perform(mover(pq, "traslado", BODEGA).param("bodega", "BOD-002").param("observacion", "Camión de las 14:00"))
                .andExpect(flash().attributeExists("ok"));
        assertThat(paquete(pq).getEstado()).isEqualTo(EstadoPaquete.EN_TRASLADO);

        // AC-039.1: no se desactiva una bodega con paquetes en camino hacia ella.
        mvc.perform(post("/bodegas/BOD-002/desactivar").with(BODEGA).with(csrf()))
                .andExpect(flash().attribute("error", "La bodega tiene 1 paquete(s) en ella o en camino"));

        // AC-043.1: un paquete en traslado solo se recibe en su bodega destino.
        mvc.perform(mover(pq, "recepcion", BODEGA).param("bodega", "BOD-001"))
                .andExpect(flash().attribute("error", "El paquete va en traslado hacia BOD-002"));
        mvc.perform(mover(pq, "recepcion", BODEGA).param("bodega", "BOD-002")).andExpect(flash().attributeExists("ok"));
        mvc.perform(mover(pq, "despacho", BODEGA)).andExpect(flash().attributeExists("ok"));
        assertThat(paquete(pq).getEstado()).isEqualTo(EstadoPaquete.EN_RUTA);

        // AC-054.2: la entrega exige el nombre de quien recibe.
        mvc.perform(mover(pq, "entrega", MENSAJERO))
                .andExpect(flash().attribute("error", "El nombre de quien recibe es obligatorio"));
        mvc.perform(mover(pq, "entrega", MENSAJERO).param("recibidoPor", "Marta Rincón"))
                .andExpect(flash().attributeExists("ok"));
        assertThat(paquete(pq).getEstado()).isEqualTo(EstadoPaquete.ENTREGADO);
        assertThat(paquete(pq).getUbicacion()).isEqualTo("Entregado a Marta Rincón");

        // AC-057.1: el historial queda completo y en orden.
        assertThat(movimientos.findByPaquete_CodigoOrderBySecuenciaAsc(pq)).extracting(Movimiento::getTipo)
                .containsExactly(TipoMovimiento.REGISTRO, TipoMovimiento.RECEPCION, TipoMovimiento.ALMACENAMIENTO,
                        TipoMovimiento.TRASLADO, TipoMovimiento.RECEPCION, TipoMovimiento.DESPACHO,
                        TipoMovimiento.ENTREGA);

        // AC-031.1: no se salta de ABIERTA a CERRADA; AC-030.1 y AC-032.1: EN_PROCESO y luego CERRADA.
        mvc.perform(post("/ordenes/" + orden + "/estado").with(JEFE).with(csrf()).param("nuevo", "CERRADA"))
                .andExpect(flash().attribute("error", "Cambio de estado no permitido: la orden está ABIERTA"));
        mvc.perform(post("/ordenes/" + orden + "/estado").with(JEFE).with(csrf()).param("nuevo", "EN_PROCESO"))
                .andExpect(flash().attributeExists("ok"));
        mvc.perform(post("/ordenes/" + orden + "/estado").with(JEFE).with(csrf()).param("nuevo", "CERRADA"))
                .andExpect(flash().attributeExists("ok"));
        Orden cerrada = ordenes.findByCodigo(orden).orElseThrow();
        assertThat(cerrada.getEstado()).isEqualTo(EstadoOrden.CERRADA);
        assertThat(cerrada.getEstadoCambiadoPor()).isEqualTo("jefe1@paqtrack.test");
    }

    @Test
    void ac032_1_noSeCierraUnaOrdenConPaquetesSinEntregar() throws Exception {
        String pq = crearOrdenConPaquete();
        String orden = pq.substring(0, 13);
        mvc.perform(post("/ordenes/" + orden + "/estado").with(JEFE).with(csrf()).param("nuevo", "EN_PROCESO"));
        mvc.perform(post("/ordenes/" + orden + "/estado").with(JEFE).with(csrf()).param("nuevo", "CERRADA"))
                .andExpect(flash().attribute("error", "La orden tiene 1 paquete(s) sin entregar"));
        assertThat(ordenes.findByCodigo(orden).orElseThrow().getEstado()).isEqualTo(EstadoOrden.EN_PROCESO);
    }

    @Test
    void ac050_1_unMovimientoIncompatibleSeRechazaYQuedaEnLaAuditoria() throws Exception {
        String pq = crearOrdenConPaquete();
        long antes = movimientos.countByPaquete_Codigo(pq);
        mvc.perform(mover(pq, "despacho", BODEGA))
                .andExpect(flash().attribute("error", "Movimiento no permitido: el paquete está REGISTRADO"));
        assertThat(paquete(pq).getEstado()).isEqualTo(EstadoPaquete.REGISTRADO);
        assertThat(movimientos.countByPaquete_Codigo(pq)).isEqualTo(antes);
        // AC-061.1
        assertThat(auditoria.findAll()).anyMatch(r -> r.getAccion().equals("Registrar movimiento DESPACHO")
                && r.getObjeto().equals(pq) && r.getResultado().startsWith("RECHAZO"));
    }

    @Test
    void ac053_1_unMovimientoSobreUnaVersionViejaSeRechaza() throws Exception {
        String pq = crearOrdenConPaquete();
        Long versionVista = paquete(pq).getVersion();
        mvc.perform(mover(pq, "recepcion", BODEGA).param("bodega", "BOD-001").param("version", versionVista.toString()))
                .andExpect(flash().attributeExists("ok"));
        // Un segundo operador habia abierto la ficha con la version anterior.
        mvc.perform(mover(pq, "despacho", BODEGA).param("version", versionVista.toString()))
                .andExpect(flash().attribute("error", MovimientoController.MENSAJE_CONCURRENCIA));
        assertThat(paquete(pq).getEstado()).isEqualTo(EstadoPaquete.EN_BODEGA);
    }

    @Test
    void ac036_1_yAc037_2_bodegaRepetidaSeRechazaSinConsumirCodigo() throws Exception {
        long antes = bodegas.count();
        mvc.perform(post("/bodegas/nueva").with(BODEGA).with(csrf())
                        .param("nombre", " bodega central ").param("ciudad", "Bucaramanga").param("tipo", "BODEGA"))
                .andExpect(status().isOk());
        assertThat(bodegas.count()).isEqualTo(antes);
        mvc.perform(post("/bodegas/nueva").with(BODEGA).with(csrf())
                        .param("nombre", "Punto Integración").param("ciudad", "Pamplona").param("tipo", "PUNTO_DE_ATENCION"))
                .andExpect(status().is3xxRedirection());
        List<Bodega> todas = bodegas.findAllByOrderByCodigoAsc();
        assertThat(todas.get(todas.size() - 1).getCodigo()).isEqualTo(String.format("BOD-%03d", antes + 1));
    }

    @Test
    void ac058_1_elHistorialNoSePuedeBorrar() throws Exception {
        String pq = crearOrdenConPaquete();
        Movimiento registro = movimientos.findByPaquete_CodigoOrderBySecuenciaAsc(pq).get(0);
        assertThatThrownBy(() -> movimientos.delete(registro)).hasRootCauseInstanceOf(IllegalStateException.class);
        assertThat(movimientos.countByPaquete_Codigo(pq)).isEqualTo(1);
    }

    @Test
    void ac040_1_unaBodegaNoSePuedeBorrar() {
        Bodega bodega = bodegas.findByCodigo("BOD-001").orElseThrow();
        assertThatThrownBy(() -> bodegas.delete(bodega)).hasRootCauseInstanceOf(IllegalStateException.class);
        assertThat(bodegas.findByCodigo("BOD-001")).isPresent();
    }

    @Test
    void cr002_laPaginaDeAterrizajePresentaPaqTrack() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Que ningún paquete pierda su rastro")));
    }

    @Test
    void ac059_1_rastrearSinDistinguirMayusculas() throws Exception {
        String pq = crearOrdenConPaquete();
        mvc.perform(get("/paquetes/rastrear").param("codigo", pq.toLowerCase()).with(MENSAJERO))
                .andExpect(status().is3xxRedirection());
        mvc.perform(get("/paquetes/" + pq).with(MENSAJERO)).andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Paquete frágil: manipular con cuidado")));
    }
    // ----- CR-003: ciudades de Colombia desde API Colombia -----

    private static final List<String> CIUDADES = List.of("Bucaramanga (Santander)", "Cúcuta (Norte de Santander)");

    private void apiConCiudades() {
        org.mockito.Mockito.when(apiColombia.ciudades()).thenReturn(CIUDADES);
        org.mockito.Mockito.when(apiColombia.buscar(org.mockito.ArgumentMatchers.anyString())).thenAnswer(i ->
                CIUDADES.stream().filter(c -> c.equalsIgnoreCase(i.getArgument(0, String.class).trim())).findFirst());
    }

    private MockHttpServletRequestBuilder ordenHacia(String ciudad) {
        return post("/ordenes/nueva").with(ASESOR).with(csrf())
                .param("remitenteNombre", "Pedro Páez").param("remitenteTelefono", "3001234567")
                .param("destinatarioNombre", "Marta Rincón").param("destinatarioTelefono", "3109876543")
                .param("destinatarioDireccion", "Calle 10 # 20-30").param("destinatarioCiudad", ciudad);
    }

    @Test
    void cr003_ac065_1_elFormularioSugiereLasCiudadesDeLaApi() throws Exception {
        apiConCiudades();
        mvc.perform(get("/ordenes/nueva").with(ASESOR)).andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("list=\"ciudades-colombia\"")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("<option value=\"Cúcuta (Norte de Santander)\">")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("API Colombia")));
    }

    @Test
    void cr003_ac066_1_ciudadFueraDeLaListaSeRechaza() throws Exception {
        apiConCiudades();
        long antes = ordenes.count();
        mvc.perform(ordenHacia("Ciudad Inventada")).andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Elige una ciudad de la lista oficial de Colombia")));
        assertThat(ordenes.count()).isEqualTo(antes);
    }

    @Test
    void cr003_ac066_2_laCiudadSeGuardaComoEnLaLista() throws Exception {
        apiConCiudades();
        mvc.perform(ordenHacia("cúcuta (norte de santander)")).andExpect(status().is3xxRedirection());
        assertThat(ordenes.findAllByOrderByCreadoEnDesc().get(0).getDestinatarioCiudad())
                .isEqualTo("Cúcuta (Norte de Santander)");
    }

    @Test
    void cr003_ac067_1_sinApiSeEscribeLaCiudadAMano() throws Exception {
        mvc.perform(get("/ordenes/nueva").with(ASESOR)).andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("No se pudo consultar API Colombia; escribe la ciudad")))
                .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("list=\"ciudades-colombia\""))));
        mvc.perform(ordenHacia("Cúcuta")).andExpect(status().is3xxRedirection());
        assertThat(ordenes.findAllByOrderByCreadoEnDesc().get(0).getDestinatarioCiudad()).isEqualTo("Cúcuta");
    }
}