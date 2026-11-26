package co.edu.uts.paqtrack.seguridad;

import co.edu.uts.paqtrack.repositorio.AuditoriaRepository;
import co.edu.uts.paqtrack.repositorio.UsuarioRepository;
import co.edu.uts.paqtrack.util.Correos;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

/** REQ-PT-002 a REQ-PT-004. */
@Component
public class ManejadorFalloLogin implements AuthenticationFailureHandler {

    /** SUP-01: 5 intentos fallidos seguidos bloquean la cuenta 15 minutos. */
    public static final int MAX_INTENTOS_FALLIDOS = 5;
    public static final Duration DURACION_BLOQUEO = Duration.ofMinutes(15);

    private final UsuarioRepository usuarios;
    private final AuditoriaRepository auditoria;

    public ManejadorFalloLogin(UsuarioRepository usuarios, AuditoriaRepository auditoria) {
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
            registrarIntentoFallido(correo);
        }
        auditoria.registrar(correo, "-", "Iniciar sesión", correo, "RECHAZO: " + motivo);
        response.sendRedirect(request.getContextPath() + "/login?error=" + motivo);
    }

    /** REQ-PT-004: cuenta los intentos fallidos y bloquea al quinto. */
    private void registrarIntentoFallido(String correo) {
        usuarios.findByCorreo(correo).ifPresent(u -> {
            Instant ahora = Instant.now();
            if (u.estaBloqueado(ahora)) {
                return;
            }
            if (u.getBloqueadoHasta() != null) {
                // El bloqueo anterior ya vencio: se empieza a contar de nuevo.
                u.setBloqueadoHasta(null);
                u.setIntentosFallidos(0);
            }
            u.setIntentosFallidos(u.getIntentosFallidos() + 1);
            if (u.getIntentosFallidos() >= MAX_INTENTOS_FALLIDOS) {
                u.setBloqueadoHasta(ahora.plus(DURACION_BLOQUEO));
                u.setIntentosFallidos(0);
            }
            usuarios.save(u);
        });
    }
}
