package co.edu.uts.paqtrack.repositorio;

import co.edu.uts.paqtrack.modelo.TokenContrasena;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TokenContrasenaRepository extends JpaRepository<TokenContrasena, Long> {

    /** BR-PT-04: el enlace vence a los 30 minutos. */
    Duration VIGENCIA_ENLACE = Duration.ofMinutes(30);

    Optional<TokenContrasena> findByToken(String token);

    long countByCorreoAndCreadoEnAfter(String correo, Instant desde);

    /** Crea un enlace de un solo uso para el correo y devuelve la URL completa (HU-02 y HU-03). */
    default String crearEnlace(String correo, Instant ahora, String urlBase) {
        TokenContrasena t = new TokenContrasena();
        t.setToken(UUID.randomUUID().toString());
        t.setCorreo(correo);
        t.setCreadoEn(ahora);
        t.setExpiraEn(ahora.plus(VIGENCIA_ENLACE));
        t.setUsado(false);
        save(t);
        return urlBase + "/restablecer?token=" + t.getToken();
    }

    /** REQ-PT-007: el enlace sirve si no se ha usado y tiene menos de 30 minutos. */
    default Optional<TokenContrasena> buscarVigente(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        Instant ahora = Instant.now();
        return findByToken(token).filter(t -> !t.isUsado()).filter(t -> ahora.isBefore(t.getExpiraEn()));
    }
}
