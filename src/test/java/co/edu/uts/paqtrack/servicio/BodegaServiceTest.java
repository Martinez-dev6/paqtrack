package co.edu.uts.paqtrack.servicio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import co.edu.uts.paqtrack.modelo.Bodega;
import co.edu.uts.paqtrack.modelo.EstadoPaquete;
import co.edu.uts.paqtrack.modelo.Rol;
import co.edu.uts.paqtrack.modelo.TipoBodega;
import co.edu.uts.paqtrack.modelo.Usuario;
import co.edu.uts.paqtrack.repositorio.BodegaRepository;
import co.edu.uts.paqtrack.repositorio.PaqueteRepository;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** HU-10 a nivel de servicio, con los repositorios simulados (sin MongoDB). */
class BodegaServiceTest {

    private final BodegaRepository bodegas = mock(BodegaRepository.class);
    private final PaqueteRepository paquetes = mock(PaqueteRepository.class);
    private final ContadorService contadores = mock(ContadorService.class);
    private final UsuarioActual usuarioActual = mock(UsuarioActual.class);
    private final AuditoriaService auditoria = mock(AuditoriaService.class);
    private final BodegaService servicio = new BodegaService(bodegas, paquetes, contadores, usuarioActual, auditoria);

    @BeforeEach
    void preparar() {
        Usuario operador = new Usuario();
        operador.setCorreo("bodega1@paqtrack.test");
        operador.setRol(Rol.OPERADOR_BODEGA);
        when(usuarioActual.exigirRol(any(Rol[].class))).thenReturn(operador);
    }

    @Test
    void ac035_1_registroExitoso_creaLaBodegaActivaConElSiguienteCodigo() {
        when(contadores.siguiente("bodegas")).thenReturn(3L);
        Bodega b = servicio.registrar("Bodega Central", "Bucaramanga", TipoBodega.BODEGA);
        assertThat(b.getCodigo()).isEqualTo("BOD-003");
        assertThat(b.isActiva()).isTrue();
        verify(bodegas).save(b);
    }

    @ParameterizedTest(name = "\"{0}\" en {1}")
    @CsvSource({"'Bodega Central', Bucaramanga", "' bodega central ', Bucaramanga"})
    void ac036_1_nombreRepetidoEnLaMismaCiudad_seRechazaSinConsumirCodigo(String nombre, String ciudad) {
        when(bodegas.existsByNombreNormalizadoAndCiudadNormalizada("bodega central", "bucaramanga")).thenReturn(true);
        assertThatThrownBy(() -> servicio.registrar(nombre, ciudad, TipoBodega.BODEGA))
                .hasMessage("Ya existe una bodega con ese nombre en Bucaramanga");
        verify(contadores, never()).siguiente(anyString());
    }

    @Test
    void ac036_1_mismoNombreEnOtraCiudad_seAcepta() {
        when(bodegas.existsByNombreNormalizadoAndCiudadNormalizada("bodega central", "bucaramanga")).thenReturn(true);
        when(contadores.siguiente("bodegas")).thenReturn(4L);
        assertThat(servicio.registrar("Bodega Central", "Cúcuta", TipoBodega.BODEGA).getCodigo()).isEqualTo("BOD-004");
    }

    @ParameterizedTest(name = "{0} en bodega y {1} en camino -> desactiva={2}")
    @CsvSource({"0, 0, true", "1, 0, false", "0, 2, false"})
    void ac039_1_desactivarUnaBodegaConPaquetes(long enBodega, long enCamino, boolean desactiva) {
        Bodega b = new Bodega();
        b.setCodigo("BOD-001");
        b.setActiva(true);
        when(bodegas.findByCodigo("BOD-001")).thenReturn(Optional.of(b));
        when(paquetes.countByBodegaCodigoAndEstado("BOD-001", EstadoPaquete.EN_BODEGA)).thenReturn(enBodega);
        when(paquetes.countByBodegaDestinoCodigoAndEstado("BOD-001", EstadoPaquete.EN_TRASLADO)).thenReturn(enCamino);
        if (desactiva) {
            assertThat(servicio.desactivar("BOD-001").isActiva()).isFalse();
        } else {
            assertThatThrownBy(() -> servicio.desactivar("BOD-001"))
                    .hasMessage("La bodega tiene " + (enBodega + enCamino) + " paquete(s) en ella o en camino");
            assertThat(b.isActiva()).isTrue();
            verify(bodegas, never()).save(any());
        }
    }

    @Test
    void ac038_2_reactivarUnaBodega() {
        Bodega b = new Bodega();
        b.setCodigo("BOD-003");
        b.setActiva(false);
        when(bodegas.findByCodigo("BOD-003")).thenReturn(Optional.of(b));
        assertThat(servicio.activar("BOD-003").isActiva()).isTrue();
    }

    @Test
    void ac040_1_elServicioNoTieneNingunaOperacionParaBorrar() {
        assertThat(Arrays.stream(BodegaService.class.getDeclaredMethods()).map(Method::getName))
                .noneMatch(n -> n.startsWith("borrar") || n.startsWith("eliminar") || n.startsWith("delete"));
    }
}
