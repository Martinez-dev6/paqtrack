package co.edu.uts.paqtrack.repositorio;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Method;
import java.util.Arrays;
import org.junit.jupiter.api.Test;
import org.springframework.data.mongodb.repository.MongoRepository;

/** AC-058.1: el historial no se puede editar ni borrar desde la aplicacion. */
class MovimientoRepositoryTest {

    @Test
    void ac058_1_elRepositorioDelHistorialNoTieneOperacionesParaEditarNiBorrar() {
        assertThat(MongoRepository.class.isAssignableFrom(MovimientoRepository.class)).isFalse();
        assertThat(Arrays.stream(MovimientoRepository.class.getMethods()).map(Method::getName))
                .noneMatch(n -> n.startsWith("save") || n.startsWith("delete") || n.startsWith("update"))
                .contains("insertar", "findByPaqueteCodigoOrderBySecuenciaAsc");
    }
}
