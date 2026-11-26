package co.edu.uts.forentrack.seguridad;

import co.edu.uts.forentrack.modelo.Usuario;
import co.edu.uts.forentrack.repositorio.UsuarioRepository;
import co.edu.uts.forentrack.util.Correos;
import java.time.Instant;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/** Carga el usuario de MongoDB para Spring Security. El correo es el nombre de usuario. */
@Service
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarios;

    public UsuarioDetailsService(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    @Override
    public UserDetails loadUserByUsername(String correo) throws UsernameNotFoundException {
        Usuario u = usuarios.findByCorreo(Correos.normalizar(correo))
                .orElseThrow(() -> new UsernameNotFoundException("Correo no registrado"));
        return User.withUsername(u.getCorreo())
                .password(u.getContrasenaHash())
                .roles(u.getRol().name())
                .disabled(!u.isActivo())
                .accountLocked(u.estaBloqueado(Instant.now()))
                .build();
    }
}
