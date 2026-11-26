package co.edu.uts.forentrack.repositorio;

import co.edu.uts.forentrack.modelo.RegistroAuditoria;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface AuditoriaRepository extends MongoRepository<RegistroAuditoria, String> {
}
