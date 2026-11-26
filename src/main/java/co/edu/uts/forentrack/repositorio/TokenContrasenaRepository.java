package co.edu.uts.forentrack.repositorio;

import co.edu.uts.forentrack.modelo.TokenContrasena;
import java.time.Instant;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface TokenContrasenaRepository extends MongoRepository<TokenContrasena, String> {

    Optional<TokenContrasena> findByToken(String token);

    long countByCorreoAndCreadoEnAfter(String correo, Instant desde);
}
