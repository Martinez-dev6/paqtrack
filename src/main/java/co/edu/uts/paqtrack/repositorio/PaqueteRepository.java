package co.edu.uts.paqtrack.repositorio;

import co.edu.uts.paqtrack.modelo.EstadoPaquete;
import co.edu.uts.paqtrack.modelo.Paquete;
import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PaqueteRepository extends JpaRepository<Paquete, Long> {

    Optional<Paquete> findByCodigo(String codigo);

    /**
     * REQ-PT-053: lee el paquete bloqueando su fila hasta que termine la transaccion. Si dos usuarios
     * registran un movimiento al mismo tiempo, el segundo espera y luego ve el paquete ya cambiado.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Paquete p where p.codigo = :codigo")
    Optional<Paquete> bloquearPorCodigo(@Param("codigo") String codigo);

    List<Paquete> findByOrden_CodigoOrderByCodigoAsc(String ordenCodigo);

    /** BR-PT-28: paquetes de la orden que aun no estan ENTREGADO. */
    long countByOrden_CodigoAndEstadoNot(String ordenCodigo, EstadoPaquete estado);

    /** BR-PT-35: paquetes guardados en una bodega. */
    long countByBodegaCodigoAndEstado(String bodegaCodigo, EstadoPaquete estado);

    /** BR-PT-35: paquetes en camino hacia una bodega. */
    long countByBodegaDestinoCodigoAndEstado(String bodegaDestinoCodigo, EstadoPaquete estado);
}
