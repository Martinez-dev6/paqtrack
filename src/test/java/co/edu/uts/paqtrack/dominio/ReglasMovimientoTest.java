package co.edu.uts.paqtrack.dominio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import co.edu.uts.paqtrack.modelo.EstadoOrden;
import co.edu.uts.paqtrack.modelo.EstadoPaquete;
import co.edu.uts.paqtrack.modelo.Rol;
import co.edu.uts.paqtrack.modelo.TipoMovimiento;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Maquina de estados del paquete (HU-11 y HU-12). Corre sin Spring ni MongoDB (AC-NFR-004.1).
 * Cada prueba nombra el criterio de aceptacion que verifica.
 */
class ReglasMovimientoTest {

    /** Arma una solicitud con datos validos para el movimiento, como lo haria el controlador. */
    private static SolicitudMovimiento valida(EstadoPaquete estado, TipoMovimiento tipo, Rol rol) {
        return SolicitudMovimiento.de(tipo, rol, estado)
                .ordenEn(EstadoOrden.EN_PROCESO)
                .paqueteEn("BOD-001", "Zona de recepción")
                .enTrasladoHacia(estado == EstadoPaquete.EN_TRASLADO ? "BOD-002" : null)
                .bodegaElegida(tipo == TipoMovimiento.TRASLADO ? "BOD-002"
                        : estado == EstadoPaquete.EN_TRASLADO ? "BOD-002" : "BOD-001", true)
                .ubicacionNueva("Estante A-03")
                .recibidoPor("Marta Rincón");
    }

    /** El rol que la tabla autoriza para cada movimiento (BR-PT-41). */
    private static Rol rolDe(TipoMovimiento tipo) {
        return tipo == TipoMovimiento.ENTREGA ? Rol.MENSAJERO : Rol.OPERADOR_BODEGA;
    }

    @ParameterizedTest(name = "{0} + {1} -> {3}")
    @CsvSource({
        "REGISTRADO,  RECEPCION,      OPERADOR_BODEGA, EN_BODEGA",
        "EN_BODEGA,   ALMACENAMIENTO, OPERADOR_BODEGA, EN_BODEGA",
        "EN_BODEGA,   TRASLADO,       OPERADOR_BODEGA, EN_TRASLADO",
        "EN_TRASLADO, RECEPCION,      OPERADOR_BODEGA, EN_BODEGA",
        "EN_BODEGA,   DESPACHO,       OPERADOR_BODEGA, EN_RUTA",
        "EN_RUTA,     ENTREGA,        MENSAJERO,       ENTREGADO"
    })
    void ac045_1_movimientosPermitidosPorLaMaquinaDeEstados(EstadoPaquete actual, TipoMovimiento movimiento,
                                                           Rol rol, EstadoPaquete nuevo) {
        assertThat(ReglasMovimiento.validar(valida(actual, movimiento, rol))).isEqualTo(nuevo);
    }

    @Test
    void ac045_1_laTablaTieneExactamenteLasSeisFilasDeLaEspecificacion() {
        assertThat(ReglasMovimiento.TABLA).hasSize(6);
    }

    @ParameterizedTest(name = "{0} + {1} se rechaza")
    @CsvSource({
        "REGISTRADO,  ALMACENAMIENTO",
        "REGISTRADO,  TRASLADO",
        "REGISTRADO,  DESPACHO",
        "REGISTRADO,  ENTREGA",
        "EN_BODEGA,   RECEPCION",
        "EN_BODEGA,   ENTREGA",
        "EN_TRASLADO, ALMACENAMIENTO",
        "EN_TRASLADO, TRASLADO",
        "EN_TRASLADO, DESPACHO",
        "EN_TRASLADO, ENTREGA",
        "EN_RUTA,     RECEPCION",
        "EN_RUTA,     ALMACENAMIENTO",
        "EN_RUTA,     TRASLADO",
        "EN_RUTA,     DESPACHO",
        "ENTREGADO,   RECEPCION",
        "ENTREGADO,   ENTREGA"
    })
    void ac050_1_movimientosIncompatiblesSeRechazan(EstadoPaquete actual, TipoMovimiento movimiento) {
        assertThatThrownBy(() -> ReglasMovimiento.validar(valida(actual, movimiento, rolDe(movimiento))))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessage("Movimiento no permitido: el paquete está " + actual);
    }

    @Test
    void ac050_1_ningunMovimientoSalvoLosDeLaTablaEsPosible() {
        int permitidos = 0;
        for (EstadoPaquete estado : EstadoPaquete.values()) {
            for (TipoMovimiento tipo : TipoMovimiento.values()) {
                if (ReglasMovimiento.fila(estado, tipo).isPresent()) {
                    permitidos++;
                }
            }
        }
        assertThat(permitidos).isEqualTo(6);
        assertThat(ReglasMovimiento.fila(EstadoPaquete.ENTREGADO, TipoMovimiento.TRASLADO)).isEmpty();
    }

    @Test
    void ac043_1_recepcionDesdeMostradorEnBodegaActivaSeAcepta() {
        SolicitudMovimiento s = SolicitudMovimiento.de(TipoMovimiento.RECEPCION, Rol.OPERADOR_BODEGA,
                EstadoPaquete.REGISTRADO).bodegaElegida("BOD-001", true);
        assertThat(ReglasMovimiento.validar(s)).isEqualTo(EstadoPaquete.EN_BODEGA);
    }

    @Test
    void ac043_1_recepcionEnBodegaInactivaSeRechaza() {
        SolicitudMovimiento s = SolicitudMovimiento.de(TipoMovimiento.RECEPCION, Rol.OPERADOR_BODEGA,
                EstadoPaquete.REGISTRADO).bodegaElegida("BOD-004", false);
        assertThatThrownBy(() -> ReglasMovimiento.validar(s)).hasMessage("La bodega BOD-004 está inactiva");
    }

    @Test
    void ac042_1_recepcionEnLaBodegaDestinoDelTrasladoSeAcepta() {
        SolicitudMovimiento s = SolicitudMovimiento.de(TipoMovimiento.RECEPCION, Rol.OPERADOR_BODEGA,
                EstadoPaquete.EN_TRASLADO).paqueteEn("BOD-001", null).enTrasladoHacia("BOD-002")
                .bodegaElegida("BOD-002", true);
        assertThat(ReglasMovimiento.validar(s)).isEqualTo(EstadoPaquete.EN_BODEGA);
    }

    @Test
    void ac043_1_recepcionEnOtraBodegaDistintaAlDestinoDelTrasladoSeRechaza() {
        SolicitudMovimiento s = SolicitudMovimiento.de(TipoMovimiento.RECEPCION, Rol.OPERADOR_BODEGA,
                EstadoPaquete.EN_TRASLADO).paqueteEn("BOD-001", null).enTrasladoHacia("BOD-002")
                .bodegaElegida("BOD-003", true);
        assertThatThrownBy(() -> ReglasMovimiento.validar(s)).hasMessage("El paquete va en traslado hacia BOD-002");
    }

    @ParameterizedTest(name = "traslado hacia {0} (activa={1}) -> acepta={2}")
    @CsvSource({
        "BOD-002, true,  true",
        "BOD-001, true,  false",
        "BOD-004, false, false"
    })
    void ac051_1_destinoDelTraslado(String destino, boolean activa, boolean acepta) {
        SolicitudMovimiento s = SolicitudMovimiento.de(TipoMovimiento.TRASLADO, Rol.OPERADOR_BODEGA,
                EstadoPaquete.EN_BODEGA).paqueteEn("BOD-001", "Estante A-03").bodegaElegida(destino, activa);
        if (acepta) {
            assertThat(ReglasMovimiento.validar(s)).isEqualTo(EstadoPaquete.EN_TRASLADO);
        } else {
            assertThatThrownBy(() -> ReglasMovimiento.validar(s)).hasMessage("El destino debe ser otra bodega activa");
        }
    }

    @ParameterizedTest(name = "{0} no puede registrar {2}")
    @CsvSource({
        "OPERADOR_BODEGA,   EN_RUTA,    ENTREGA",
        "MENSAJERO,         EN_BODEGA,  DESPACHO",
        "ADMINISTRADOR,     EN_BODEGA,  TRASLADO",
        "COORDINADOR_RUTAS, REGISTRADO, RECEPCION",
        "AUDITOR,           EN_BODEGA,  ALMACENAMIENTO",
        "CONSULTOR,         EN_RUTA,    ENTREGA"
    })
    void ac052_1_movimientoConUnRolNoAutorizado(Rol rol, EstadoPaquete estado, TipoMovimiento movimiento) {
        assertThat(ReglasMovimiento.rolAutorizado(movimiento, rol)).isFalse();
        assertThatThrownBy(() -> ReglasMovimiento.validar(valida(estado, movimiento, rol)))
                .hasMessage("Acceso no autorizado");
    }

    @ParameterizedTest(name = "{0} en estado {1} ve {2}")
    @CsvSource(delimiter = ';', value = {
        "OPERADOR_BODEGA; REGISTRADO;  RECEPCION",
        "OPERADOR_BODEGA; EN_BODEGA;   ALMACENAMIENTO,TRASLADO,DESPACHO",
        "OPERADOR_BODEGA; EN_TRASLADO; RECEPCION",
        "OPERADOR_BODEGA; EN_RUTA;     ''",
        "MENSAJERO;       EN_RUTA;     ENTREGA",
        "MENSAJERO;       EN_BODEGA;   ''",
        "ADMINISTRADOR;   EN_BODEGA;   ''",
        "AUDITOR;         REGISTRADO;  ''"
    })
    void ac044_1_accionesSegunElEstadoYElRol(Rol rol, EstadoPaquete estado, String esperadas) {
        List<TipoMovimiento> esperado = esperadas.isBlank() ? List.of()
                : java.util.Arrays.stream(esperadas.split(",")).map(String::trim).map(TipoMovimiento::valueOf).toList();
        assertThat(ReglasMovimiento.permitidos(estado, EstadoOrden.EN_PROCESO, rol))
                .containsExactlyElementsOf(esperado);
    }

    @Test
    void ac033_2_ordenCerradaNoAdmiteMovimientos() {
        SolicitudMovimiento s = valida(EstadoPaquete.EN_BODEGA, TipoMovimiento.DESPACHO, Rol.OPERADOR_BODEGA)
                .ordenEn(EstadoOrden.CERRADA);
        assertThatThrownBy(() -> ReglasMovimiento.validar(s)).hasMessage("La orden está cerrada: no admite movimientos");
        assertThat(ReglasMovimiento.permitidos(EstadoPaquete.EN_BODEGA, EstadoOrden.CERRADA, Rol.OPERADOR_BODEGA))
                .isEmpty();
    }

    @ParameterizedTest(name = "ubicacion de {0} caracteres -> acepta={1}")
    @CsvSource({"0, false", "1, false", "2, true", "40, true", "41, false"})
    void ac054_1_longitudDeLaUbicacionInterna(int caracteres, boolean acepta) {
        SolicitudMovimiento s = valida(EstadoPaquete.EN_BODEGA, TipoMovimiento.ALMACENAMIENTO, Rol.OPERADOR_BODEGA)
                .ubicacionNueva("E".repeat(caracteres));
        if (acepta) {
            assertThat(ReglasMovimiento.validar(s)).isEqualTo(EstadoPaquete.EN_BODEGA);
        } else {
            assertThatThrownBy(() -> ReglasMovimiento.validar(s)).isInstanceOf(ReglaNegocioException.class)
                    .hasMessageContaining("ubicación");
        }
    }

    @Test
    void ac054_1_ubicacionIgualALaActualSeRechaza() {
        SolicitudMovimiento s = valida(EstadoPaquete.EN_BODEGA, TipoMovimiento.ALMACENAMIENTO, Rol.OPERADOR_BODEGA)
                .ubicacionNueva("zona de recepción");
        assertThatThrownBy(() -> ReglasMovimiento.validar(s))
                .hasMessage("La nueva ubicación debe ser distinta de la actual");
    }

    @Test
    void ac054_2_entregaSinNombreDeQuienRecibeSeRechaza() {
        SolicitudMovimiento s = valida(EstadoPaquete.EN_RUTA, TipoMovimiento.ENTREGA, Rol.MENSAJERO).recibidoPor("  ");
        assertThatThrownBy(() -> ReglasMovimiento.validar(s)).hasMessage("El nombre de quien recibe es obligatorio");
    }

    @Test
    void ac049_1_entregaConNombreDeQuienRecibe() {
        SolicitudMovimiento s = valida(EstadoPaquete.EN_RUTA, TipoMovimiento.ENTREGA, Rol.MENSAJERO)
                .recibidoPor("Marta Rincón");
        assertThat(ReglasMovimiento.validar(s)).isEqualTo(EstadoPaquete.ENTREGADO);
    }

    @Test
    void sup18_observacionDeMasDe300CaracteresSeRechaza() {
        SolicitudMovimiento s = valida(EstadoPaquete.EN_BODEGA, TipoMovimiento.DESPACHO, Rol.OPERADOR_BODEGA)
                .observacion("x".repeat(301));
        assertThatThrownBy(() -> ReglasMovimiento.validar(s)).hasMessage("La observación admite máximo 300 caracteres");
    }
}
