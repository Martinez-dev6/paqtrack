package co.edu.uts.paqtrack.repositorio;

import co.edu.uts.paqtrack.modelo.Movimiento;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Historial de los paquetes (HU-13). La entidad Movimiento es inmutable: guardar un movimiento
 * nuevo lo inserta, y editar o borrar uno existente se rechaza (REQ-PT-058).
 */
public interface MovimientoRepository extends JpaRepository<Movimiento, Long> {

    /** REQ-PT-057: del evento mas antiguo al mas reciente. */
    List<Movimiento> findByPaquete_CodigoOrderBySecuenciaAsc(String paqueteCodigo);

    long countByPaquete_Codigo(String paqueteCodigo);
}
