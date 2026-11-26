package co.edu.uts.forentrack.servicio;

import co.edu.uts.forentrack.modelo.RegistroAuditoria;
import co.edu.uts.forentrack.repositorio.AuditoriaRepository;
import java.time.Instant;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

/** REQ-FT-027: usuario, rol, accion, objeto, resultado y fecha-hora UTC. */
@Service
public class AuditoriaService {

    private final AuditoriaRepository repositorio;

    public AuditoriaService(AuditoriaRepository repositorio) {
        this.repositorio = repositorio;
    }

    public void registrar(String usuario, String rol, String accion, String objeto, String resultado) {
        RegistroAuditoria r = new RegistroAuditoria();
        r.setUsuario(usuario == null || usuario.isBlank() ? "(sin correo)" : usuario);
        r.setRol(rol == null ? "-" : rol);
        r.setAccion(accion);
        r.setObjeto(objeto);
        r.setResultado(resultado);
        r.setFechaHora(Instant.now());
        repositorio.insert(r);
    }

    /** Registra la accion a nombre del usuario que tiene la sesion iniciada. */
    public void registrarActual(String accion, String objeto, String resultado) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth instanceof AnonymousAuthenticationToken) {
            registrar("(anónimo)", "-", accion, objeto, resultado);
            return;
        }
        String rol = auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(a -> a.startsWith("ROLE_"))
                .map(a -> a.substring("ROLE_".length()))
                .findFirst()
                .orElse("-");
        registrar(auth.getName(), rol, accion, objeto, resultado);
    }
}
