package co.edu.uts.paqtrack.repositorio;

import co.edu.uts.paqtrack.modelo.Movimiento;
import java.util.List;
import org.springframework.data.repository.Repository;

/**
 * REQ-PT-058: el historial solo se agrega. A proposito NO extiende MongoRepository,
 * asi que no existen save, delete ni deleteAll: solo insertar (MovimientoInsercion) y consultar.
 */
public interface MovimientoRepository extends Repository<Movimiento, String>, MovimientoInsercion {

    /** REQ-PT-057: del evento mas antiguo al mas reciente. */
    List<Movimiento> findByPaqueteCodigoOrderBySecuenciaAsc(String paqueteCodigo);

    long countByPaqueteCodigo(String paqueteCodigo);
}
