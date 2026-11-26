package co.edu.uts.paqtrack.seguridad;

import co.edu.uts.paqtrack.repositorio.AuditoriaRepository;
import co.edu.uts.paqtrack.repositorio.UsuarioRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

/** REQ-PT-001: reinicia los intentos fallidos, audita y lleva al panel del rol. */
@Component
public class ManejadorExitoLogin implements AuthenticationSuccessHandler {

    private final UsuarioRepository usuarios;
    private final AuditoriaRepository auditoria;

    public ManejadorExitoLogin(UsuarioRepository usuarios, AuditoriaRepository auditoria) {
        this.usuarios = usuarios;
        this.auditoria = auditoria;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        usuarios.findByCorreo(authentication.getName()).ifPresent(u -> {
            u.setIntentosFallidos(0);
            u.setBloqueadoHasta(null);
            usuarios.save(u);
        });
        auditoria.registrarActual("Iniciar sesión", authentication.getName(), "ÉXITO");
        response.sendRedirect(request.getContextPath() + "/inicio");
    }
}
