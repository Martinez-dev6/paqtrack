package co.edu.uts.paqtrack.util;

import co.edu.uts.paqtrack.modelo.Rol;
import java.util.Arrays;
import java.util.Optional;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

/** Datos del usuario que tiene la sesion iniciada (correo y rol), leidos de Spring Security. */
public final class Sesion {

    private Sesion() {
    }

    public static Optional<String> correo() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            return Optional.empty();
        }
        return Optional.of(auth.getName());
    }

    public static Optional<Rol> rol() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth instanceof AnonymousAuthenticationToken) {
            return Optional.empty();
        }
        return auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(a -> a.startsWith("ROLE_"))
                .map(a -> a.substring("ROLE_".length()))
                .flatMap(a -> Arrays.stream(Rol.values()).filter(r -> r.name().equals(a)))
                .findFirst();
    }

    /**
     * BR-PT-13: ocultar un boton no basta. Los controladores vuelven a revisar el rol antes de guardar;
     * si no corresponde, se lanza AccessDeniedException y el ManejadorAccesoDenegado responde 403 y lo audita.
     */
    public static Rol exigirRol(Rol... permitidos) {
        Rol actual = rol().orElseThrow(() -> new AccessDeniedException("Acceso no autorizado"));
        if (Arrays.stream(permitidos).noneMatch(r -> r == actual)) {
            throw new AccessDeniedException("Acceso no autorizado");
        }
        return actual;
    }
}
