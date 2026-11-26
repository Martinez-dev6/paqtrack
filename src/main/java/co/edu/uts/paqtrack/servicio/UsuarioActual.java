package co.edu.uts.paqtrack.servicio;

import co.edu.uts.paqtrack.dominio.ReglaNegocioException;
import co.edu.uts.paqtrack.modelo.Rol;
import co.edu.uts.paqtrack.modelo.Usuario;
import co.edu.uts.paqtrack.repositorio.UsuarioRepository;
import java.util.Arrays;
import java.util.Optional;
import org.springframework.security.access.AccessDeniedException;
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

    public Usuario exigir() {
        return obtener().orElseThrow(() -> new ReglaNegocioException("Debes iniciar sesión"));
    }

    /**
     * BR-PT-13: ocultar un boton no basta. Los servicios vuelven a revisar el rol; si no corresponde,
     * se lanza AccessDeniedException y el ManejadorAccesoDenegado responde 403 y lo audita.
     */
    public Usuario exigirRol(Rol... permitidos) {
        Usuario u = exigir();
        if (Arrays.stream(permitidos).noneMatch(r -> r == u.getRol())) {
            throw new AccessDeniedException("Acceso no autorizado");
        }
        return u;
    }
}
