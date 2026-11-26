package co.edu.uts.paqtrack.repositorio;

import co.edu.uts.paqtrack.modelo.EstadoOrden;
import co.edu.uts.paqtrack.modelo.Orden;
import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface OrdenRepository extends MongoRepository<Orden, String> {

    Optional<Orden> findByCodigo(String codigo);

    List<Orden> findByEstadoOrderByCreadoEnDesc(EstadoOrden estado);

    List<Orden> findAllByOrderByCreadoEnDesc();
}
