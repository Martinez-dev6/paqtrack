package co.edu.uts.forentrack.seguridad;

import co.edu.uts.forentrack.servicio.AuditoriaService;
import co.edu.uts.forentrack.servicio.UsuarioService;
import co.edu.uts.forentrack.util.Correos;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

/** REQ-FT-002 a REQ-FT-004. */
@Component
public class ManejadorFalloLogin implements AuthenticationFailureHandler {

    private final UsuarioService usuarios;
    private final AuditoriaService auditoria;

    public ManejadorFalloLogin(UsuarioService usuarios, AuditoriaService auditoria) {
        this.usuarios = usuarios;
        this.auditoria = auditoria;
    }

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
                                        AuthenticationException exception) throws IOException {
        String correo = Correos.normalizar(request.getParameter("correo"));
        String motivo;
        if (exception instanceof LockedException) {
            motivo = "bloqueada";
        } else if (exception instanceof DisabledException) {
            motivo = "inactiva";
        } else {
            motivo = "credenciales";
            usuarios.registrarIntentoFallido(correo);
        }
        auditoria.registrar(correo, "-", "Iniciar sesión", correo, "RECHAZO: " + motivo);
        response.sendRedirect(request.getContextPath() + "/login?error=" + motivo);
    }
}
