package co.edu.uts.paqtrack.repositorio;

import co.edu.uts.paqtrack.modelo.Bodega;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BodegaRepository extends JpaRepository<Bodega, Long> {

    Optional<Bodega> findByCodigo(String codigo);

    boolean existsByNombreNormalizadoAndCiudadNormalizada(String nombreNormalizado, String ciudadNormalizada);

    List<Bodega> findAllByOrderByCodigoAsc();

    List<Bodega> findByActivaTrueOrderByCodigoAsc();
}
