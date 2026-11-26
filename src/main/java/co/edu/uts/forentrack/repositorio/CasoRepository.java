package co.edu.uts.forentrack.repositorio;

import co.edu.uts.forentrack.modelo.Caso;
import co.edu.uts.forentrack.modelo.EstadoCaso;
import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface CasoRepository extends MongoRepository<Caso, String> {

    Optional<Caso> findByCodigo(String codigo);

    List<Caso> findByEstadoOrderByCreadoEnDesc(EstadoCaso estado);

    List<Caso> findAllByOrderByCreadoEnDesc();
}
