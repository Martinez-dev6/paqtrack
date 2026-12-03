package co.edu.uts.paqtrack.externo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

/**
 * CR-003: lectura de API Colombia con un servidor simulado (las pruebas no salen a internet).
 * Las respuestas copian el formato real de https://api-colombia.com/api/v1/City y /Department.
 */
class ApiColombiaTest {

    private static final String DEPARTAMENTOS = """
            [{"id":23,"name":"Norte de Santander","description":"..."},
             {"id":28,"name":"Santander"},
             {"id":5,"name":"Bogotá"}]""";

    private static final String CIUDADES = """
            [{"id":1,"name":"Cúcuta","departmentId":23,"department":null,"population":711715},
             {"id":2,"name":"Bucaramanga","departmentId":28,"department":null},
             {"id":3,"name":"Ábrego","departmentId":23,"department":null},
             {"id":4,"name":"Bogotá D.C.","departmentId":5,"department":null},
             {"id":5,"name":"Sin departamento","departmentId":99,"department":null}]""";

    private final RestClient.Builder builder = RestClient.builder().baseUrl("http://api.prueba");
    private final MockRestServiceServer servidor = MockRestServiceServer.bindTo(builder).build();

    @Test
    void cr003_ac065_1_armaLaListaCiudadDepartamentoEnOrdenAlfabetico() {
        servidor.expect(requestTo("http://api.prueba/Department"))
                .andRespond(withSuccess(DEPARTAMENTOS, MediaType.APPLICATION_JSON));
        servidor.expect(requestTo("http://api.prueba/City"))
                .andRespond(withSuccess(CIUDADES, MediaType.APPLICATION_JSON));
        ApiColombia api = new ApiColombia(builder.build(), true);

        assertThat(api.ciudades()).containsExactly(
                "Ábrego (Norte de Santander)", "Bogotá D.C. (Bogotá)",
                "Bucaramanga (Santander)", "Cúcuta (Norte de Santander)");
        // BR-PT-53: la segunda vez usa la lista en memoria; no vuelve a llamar a la API.
        assertThat(api.buscar(" cúcuta (NORTE DE SANTANDER) ")).contains("Cúcuta (Norte de Santander)");
        assertThat(api.buscar("Ciudad Inventada")).isEmpty();
        servidor.verify();
    }

    @Test
    void cr003_ac067_1_siLaApiFallaLaListaQuedaVacia() {
        servidor.expect(requestTo("http://api.prueba/Department")).andRespond(withServerError());
        ApiColombia api = new ApiColombia(builder.build(), true);

        assertThat(api.ciudades()).isEmpty();
        // BR-PT-53: no reintenta en cada formulario, solo pasados 5 minutos.
        assertThat(api.ciudades()).isEmpty();
        servidor.verify();
    }

    @Test
    void sinDireccionConfiguradaNoConsultaLaApi() {
        ApiColombia api = new ApiColombia(builder.build(), false);
        assertThat(api.ciudades()).isEmpty();
        servidor.verify();
    }
}
