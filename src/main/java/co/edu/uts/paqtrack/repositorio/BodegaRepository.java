package co.edu.uts.paqtrack.repositorio;

import co.edu.uts.paqtrack.modelo.Bodega;
import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface BodegaRepository extends MongoRepository<Bodega, String> {

    Optional<Bodega> findByCodigo(String codigo);

    boolean existsByNombreNormalizadoAndCiudadNormalizada(String nombreNormalizado, String ciudadNormalizada);

    List<Bodega> findAllByOrderByCodigoAsc();

    List<Bodega> findByActivaTrueOrderByCodigoAsc();
}
