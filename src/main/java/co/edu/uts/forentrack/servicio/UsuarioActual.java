package co.edu.uts.forentrack.servicio;

import co.edu.uts.forentrack.modelo.Usuario;
import co.edu.uts.forentrack.repositorio.UsuarioRepository;
import java.util.Optional;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/** Da acceso al usuario que tiene la sesion iniciada. */
@Component
public class UsuarioActual {

    private final UsuarioRepository usuarios;

    public UsuarioActual(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    public Optional<String> correo() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            return Optional.empty();
        }
        return Optional.of(auth.getName());
    }

    public Optional<Usuario> obtener() {
        return correo().flatMap(usuarios::findByCorreo);
    }
}
