package co.edu.uts.paqtrack.repositorio;

import co.edu.uts.paqtrack.modelo.EstadoPaquete;
import co.edu.uts.paqtrack.modelo.Paquete;
import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface PaqueteRepository extends MongoRepository<Paquete, String> {

    Optional<Paquete> findByCodigo(String codigo);

    List<Paquete> findByOrdenCodigoOrderByCodigoAsc(String ordenCodigo);

    /** BR-PT-28: paquetes de la orden que aun no estan ENTREGADO. */
    long countByOrdenCodigoAndEstadoNot(String ordenCodigo, EstadoPaquete estado);

    /** BR-PT-35: paquetes guardados en una bodega. */
    long countByBodegaCodigoAndEstado(String bodegaCodigo, EstadoPaquete estado);

    /** BR-PT-35: paquetes en camino hacia una bodega. */
    long countByBodegaDestinoCodigoAndEstado(String bodegaDestinoCodigo, EstadoPaquete estado);
}
