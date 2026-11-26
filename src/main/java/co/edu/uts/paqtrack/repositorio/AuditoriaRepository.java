package co.edu.uts.paqtrack.repositorio;

import co.edu.uts.paqtrack.modelo.RegistroAuditoria;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface AuditoriaRepository extends MongoRepository<RegistroAuditoria, String> {
}
