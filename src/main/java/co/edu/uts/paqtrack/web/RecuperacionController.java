package co.edu.uts.paqtrack.web;

import co.edu.uts.paqtrack.dominio.PoliticaContrasena;
import co.edu.uts.paqtrack.modelo.TokenContrasena;
import co.edu.uts.paqtrack.modelo.Usuario;
import co.edu.uts.paqtrack.repositorio.AuditoriaRepository;
import co.edu.uts.paqtrack.repositorio.TokenContrasenaRepository;
import co.edu.uts.paqtrack.repositorio.UsuarioRepository;
import co.edu.uts.paqtrack.util.CorreoSimulado;
import co.edu.uts.paqtrack.util.Correos;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/** HU-02: recuperar la contrasena con un enlace de un solo uso. */
@Controller
public class RecuperacionController {

    /** BR-PT-06: maximo 5 solicitudes por correo en una hora. */
    public static final int MAX_SOLICITUDES_POR_HORA = 5;

    private final UsuarioRepository usuarios;
    private final TokenContrasenaRepository tokens;
    private final AuditoriaRepository auditoria;
    private final PasswordEncoder codificador;
    private final String urlBase;

    public RecuperacionController(UsuarioRepository usuarios, TokenContrasenaRepository tokens,
                                  AuditoriaRepository auditoria, PasswordEncoder codificador,
                                  @Value("${paqtrack.url-base}") String urlBase) {
        this.usuarios = usuarios;
        this.tokens = tokens;
        this.auditoria = auditoria;
        this.codificador = codificador;
        this.urlBase = urlBase;
    }

    @GetMapping("/recuperar")
    public String formulario() {
        return "recuperar";
    }

    /**
     * REQ-PT-006 y REQ-PT-008. BR-PT-05: la pantalla siempre muestra el mismo mensaje;
     * aqui se decide en silencio si se envia o no el enlace.
     */
    @PostMapping("/recuperar")
    @Transactional
    public String solicitar(@RequestParam(defaultValue = "") String correo) {
        String correoNormalizado = Correos.normalizar(correo);
        Optional<Usuario> usuario = usuarios.findByCorreo(correoNormalizado);
        if (usuario.isEmpty() || !usuario.get().isActivo()) {
            auditoria.registrar(correoNormalizado, "-", "Solicitar recuperación", correoNormalizado,
                    "SIN ENVÍO: correo no registrado o inactivo");
            return "redirect:/recuperar?enviado";
        }
        Instant ahora = Instant.now();
        long recientes = tokens.countByCorreoAndCreadoEnAfter(correoNormalizado, ahora.minus(Duration.ofHours(1)));
        if (recientes >= MAX_SOLICITUDES_POR_HORA) {
            auditoria.registrar(correoNormalizado, usuario.get().getRol().name(), "Solicitar recuperación",
                    correoNormalizado, "SIN ENVÍO: más de 5 solicitudes en una hora");
            return "redirect:/recuperar?enviado";
        }
        String enlace = tokens.crearEnlace(correoNormalizado, ahora, urlBase);
        CorreoSimulado.enviar(correoNormalizado, "Recuperación de contraseña de PaqTrack",
                "Abre este enlace para crear una contraseña nueva (un solo uso, vence en 30 minutos): " + enlace);
        auditoria.registrar(correoNormalizado, usuario.get().getRol().name(), "Solicitar recuperación",
                correoNormalizado, "ENVIADO");
        return "redirect:/recuperar?enviado";
    }

    @GetMapping("/restablecer")
    public String formularioRestablecer(@RequestParam(required = false) String token, Model modelo) {
        modelo.addAttribute("token", token);
        modelo.addAttribute("invalido", tokens.buscarVigente(token).isEmpty());
        return "restablecer";
    }

    /** REQ-PT-007 y REQ-PT-009. */
    @PostMapping("/restablecer")
    @Transactional
    public String restablecer(@RequestParam(defaultValue = "") String token,
                              @RequestParam(defaultValue = "") String contrasena,
                              @RequestParam(defaultValue = "") String confirmacion,
                              Model modelo) {
        modelo.addAttribute("token", token);
        Optional<TokenContrasena> vigente = tokens.buscarVigente(token);
        Optional<Usuario> usuario = vigente.flatMap(t -> usuarios.findByCorreo(t.getCorreo()));
        if (usuario.isEmpty()) {
            modelo.addAttribute("invalido", true);
            return "restablecer";
        }
        List<String> errores = PoliticaContrasena.validar(contrasena);
        if (!Objects.equals(contrasena, confirmacion)) {
            errores.add("Las dos contraseñas no coinciden");
        }
        if (!errores.isEmpty()) {
            modelo.addAttribute("invalido", false);
            modelo.addAttribute("errores", errores);
            return "restablecer";
        }
        Usuario u = usuario.get();
        u.setContrasenaHash(codificador.encode(contrasena));
        u.setIntentosFallidos(0);
        u.setBloqueadoHasta(null);
        usuarios.save(u);
        TokenContrasena t = vigente.get();
        t.setUsado(true);
        tokens.save(t);
        auditoria.registrar(u.getCorreo(), u.getRol().name(), "Cambiar contraseña", u.getCorreo(), "ÉXITO");
        return "redirect:/login?restablecida";
    }
}
