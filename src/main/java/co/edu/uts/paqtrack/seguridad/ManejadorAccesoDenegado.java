package co.edu.uts.paqtrack.seguridad;

import co.edu.uts.paqtrack.repositorio.AuditoriaRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

/** REQ-PT-015: niega, no ejecuta y deja el intento en la auditoria. */
@Component
public class ManejadorAccesoDenegado implements AccessDeniedHandler {

    private final AuditoriaRepository auditoria;

    public ManejadorAccesoDenegado(AuditoriaRepository auditoria) {
        this.auditoria = auditoria;
    }

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                       AccessDeniedException exception) throws IOException, ServletException {
        auditoria.registrarActual("Acceso no autorizado", request.getMethod() + " " + request.getRequestURI(),
                "RECHAZO");
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        request.getRequestDispatcher("/acceso-denegado").forward(request, response);
    }
}
