package co.edu.uts.forentrack.repositorio;

import co.edu.uts.forentrack.modelo.Evidencia;
import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface EvidenciaRepository extends MongoRepository<Evidencia, String> {

    Optional<Evidencia> findByCodigo(String codigo);

    List<Evidencia> findByCasoCodigoOrderByCodigoAsc(String casoCodigo);
}
