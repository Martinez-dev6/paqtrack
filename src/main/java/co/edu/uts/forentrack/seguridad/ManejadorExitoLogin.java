package co.edu.uts.forentrack.seguridad;

import co.edu.uts.forentrack.servicio.AuditoriaService;
import co.edu.uts.forentrack.servicio.UsuarioService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

/** REQ-FT-001: reinicia los intentos fallidos, audita y lleva al menu del rol. */
@Component
public class ManejadorExitoLogin implements AuthenticationSuccessHandler {

    private final UsuarioService usuarios;
    private final AuditoriaService auditoria;

    public ManejadorExitoLogin(UsuarioService usuarios, AuditoriaService auditoria) {
        this.usuarios = usuarios;
        this.auditoria = auditoria;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        usuarios.registrarInicioExitoso(authentication.getName());
        auditoria.registrarActual("Iniciar sesión", authentication.getName(), "ÉXITO");
        response.sendRedirect(request.getContextPath() + "/");
    }
}
