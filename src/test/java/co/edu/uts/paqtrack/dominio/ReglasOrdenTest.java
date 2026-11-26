package co.edu.uts.paqtrack.dominio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import co.edu.uts.paqtrack.modelo.EstadoOrden;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Estado de la orden (HU-09). Corre sin Spring ni MongoDB. */
class ReglasOrdenTest {

    @ParameterizedTest(name = "{0} -> {1}: acepta={2}")
    @CsvSource({
        "ABIERTA,    EN_PROCESO, true",
        "EN_PROCESO, CERRADA,    true",
        "ABIERTA,    CERRADA,    false",
        "EN_PROCESO, ABIERTA,    false",
        "CERRADA,    EN_PROCESO, false",
        "CERRADA,    ABIERTA,    false",
        "ABIERTA,    ABIERTA,    false"
    })
    void ac031_1_transicionesPermitidasYProhibidas(EstadoOrden actual, EstadoOrden nuevo, boolean acepta) {
        if (acepta) {
            assertThatCode(() -> ReglasOrden.validarCambio(actual, nuevo, 0)).doesNotThrowAnyException();
        } else {
            assertThatThrownBy(() -> ReglasOrden.validarCambio(actual, nuevo, 0))
                    .isInstanceOf(ReglaNegocioException.class)
                    .hasMessage("Cambio de estado no permitido: la orden está " + actual);
        }
    }

    @ParameterizedTest(name = "{0} paquetes, {1} entregados -> cierra={2}")
    @CsvSource({"3, 3, true", "3, 2, false", "0, 0, true"})
    void ac032_1_cierreSegunLosPaquetesEntregados(int total, int entregados, boolean cierra) {
        long sinEntregar = total - entregados;
        if (cierra) {
            assertThatCode(() -> ReglasOrden.validarCambio(EstadoOrden.EN_PROCESO, EstadoOrden.CERRADA, sinEntregar))
                    .doesNotThrowAnyException();
        } else {
            assertThatThrownBy(() -> ReglasOrden.validarCambio(EstadoOrden.EN_PROCESO, EstadoOrden.CERRADA, sinEntregar))
                    .hasMessage("La orden tiene " + sinEntregar + " paquete(s) sin entregar");
        }
    }

    @Test
    void ac030_1_pasarAEnProcesoNoDependeDeLosPaquetes() {
        assertThatCode(() -> ReglasOrden.validarCambio(EstadoOrden.ABIERTA, EstadoOrden.EN_PROCESO, 5))
                .doesNotThrowAnyException();
    }

    @Test
    void ac033_1_ordenCerradaNoAdmitePaquetesNuevos() {
        assertThatThrownBy(() -> ReglasOrden.validarRegistroPaquete(EstadoOrden.CERRADA))
                .hasMessage("La orden está cerrada: no admite paquetes nuevos");
        assertThatCode(() -> ReglasOrden.validarRegistroPaquete(EstadoOrden.EN_PROCESO)).doesNotThrowAnyException();
    }

    @Test
    void ac033_3_ordenCerradaNoTieneEstadoSiguiente() {
        assertThat(ReglasOrden.siguiente(EstadoOrden.CERRADA)).isEmpty();
        assertThat(ReglasOrden.siguiente(EstadoOrden.ABIERTA)).contains(EstadoOrden.EN_PROCESO);
        assertThat(ReglasOrden.siguiente(EstadoOrden.EN_PROCESO)).contains(EstadoOrden.CERRADA);
    }
}
