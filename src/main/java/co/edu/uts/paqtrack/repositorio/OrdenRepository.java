package co.edu.uts.paqtrack.repositorio;

import co.edu.uts.paqtrack.modelo.EstadoOrden;
import co.edu.uts.paqtrack.modelo.Orden;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrdenRepository extends JpaRepository<Orden, Long> {

    Optional<Orden> findByCodigo(String codigo);

    List<Orden> findByEstadoOrderByCreadoEnDesc(EstadoOrden estado);

    List<Orden> findAllByOrderByCreadoEnDesc();
}
