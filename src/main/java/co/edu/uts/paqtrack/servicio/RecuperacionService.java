package co.edu.uts.paqtrack.servicio;

import co.edu.uts.paqtrack.dominio.ReglaNegocioException;
import co.edu.uts.paqtrack.modelo.TokenContrasena;
import co.edu.uts.paqtrack.modelo.Usuario;
import co.edu.uts.paqtrack.repositorio.TokenContrasenaRepository;
import co.edu.uts.paqtrack.repositorio.UsuarioRepository;
import co.edu.uts.paqtrack.util.Correos;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/** HU-02: recuperar la contrasena. Tambien crea el enlace inicial de los usuarios nuevos (ACL-03). */
@Service
public class RecuperacionService {

    /** BR-PT-04: el enlace vence a los 30 minutos. */
    public static final Duration VIGENCIA_ENLACE = Duration.ofMinutes(30);
    /** BR-PT-06: maximo 5 solicitudes por correo en una hora. */
    public static final int MAX_SOLICITUDES_POR_HORA = 5;

    private final UsuarioRepository usuarios;
    private final TokenContrasenaRepository tokens;
    private final CorreoService correo;
    private final AuditoriaService auditoria;
    private final PasswordEncoder codificador;
    private final String urlBase;

    public RecuperacionService(UsuarioRepository usuarios, TokenContrasenaRepository tokens,
                               CorreoService correo, AuditoriaService auditoria,
                               PasswordEncoder codificador,
                               @Value("${paqtrack.url-base}") String urlBase) {
        this.usuarios = usuarios;
        this.tokens = tokens;
        this.correo = correo;
        this.auditoria = auditoria;
        this.codificador = codificador;
        this.urlBase = urlBase;
    }

    /**
     * REQ-PT-006 y REQ-PT-008. La pantalla siempre muestra el mismo mensaje;
     * este metodo decide en silencio si envia o no el enlace.
     */
    public void solicitar(String correoIngresado) {
        String correoNormalizado = Correos.normalizar(correoIngresado);
        Optional<Usuario> usuario = usuarios.findByCorreo(correoNormalizado);
        if (usuario.isEmpty() || !usuario.get().isActivo()) {
            auditoria.registrar(correoNormalizado, "-", "Solicitar recuperación", correoNormalizado,
                    "SIN ENVÍO: correo no registrado o inactivo");
            return;
        }
        Instant ahora = Instant.now();
        long recientes = tokens.countByCorreoAndCreadoEnAfter(correoNormalizado, ahora.minus(Duration.ofHours(1)));
        if (recientes >= MAX_SOLICITUDES_POR_HORA) {
            auditoria.registrar(correoNormalizado, usuario.get().getRol().name(), "Solicitar recuperación",
                    correoNormalizado, "SIN ENVÍO: más de 5 solicitudes en una hora");
            return;
        }
        String enlace = crearEnlace(correoNormalizado, ahora);
        correo.enviar(correoNormalizado, "Recuperación de contraseña de PaqTrack",
                "Abre este enlace para crear una contraseña nueva (un solo uso, vence en 30 minutos): " + enlace);
        auditoria.registrar(correoNormalizado, usuario.get().getRol().name(), "Solicitar recuperación",
                correoNormalizado, "ENVIADO");
    }

    /** Crea un enlace de un solo uso para el correo y devuelve la URL completa. */
    public String crearEnlace(String correoNormalizado, Instant ahora) {
        TokenContrasena t = new TokenContrasena();
        t.setToken(UUID.randomUUID().toString());
        t.setCorreo(correoNormalizado);
        t.setCreadoEn(ahora);
        t.setExpiraEn(ahora.plus(VIGENCIA_ENLACE));
        t.setUsado(false);
        tokens.save(t);
        return urlBase + "/restablecer?token=" + t.getToken();
    }

    /** REQ-PT-007: el enlace sirve si no se ha usado y tiene menos de 30 minutos. */
    public Optional<TokenContrasena> buscarVigente(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        Instant ahora = Instant.now();
        return tokens.findByToken(token)
                .filter(t -> !t.isUsado())
                .filter(t -> ahora.isBefore(t.getExpiraEn()));
    }

    /**
     * REQ-PT-009. Devuelve los errores de la contrasena; lista vacia si se cambio.
     *
     * @throws ReglaNegocioException si el enlace no es valido o ya vencio
     */
    public List<String> restablecer(String token, String nueva, String confirmacion) {
        TokenContrasena t = buscarVigente(token).orElseThrow(() ->
                new ReglaNegocioException("El enlace no es válido o ya venció. Solicita uno nuevo."));
        List<String> errores = PoliticaContrasena.validar(nueva);
        if (!Objects.equals(nueva, confirmacion)) {
            errores.add("Las dos contraseñas no coinciden");
        }
        if (!errores.isEmpty()) {
            return errores;
        }
        Usuario u = usuarios.findByCorreo(t.getCorreo()).orElseThrow(() ->
                new ReglaNegocioException("El enlace no es válido o ya venció. Solicita uno nuevo."));
        u.setContrasenaHash(codificador.encode(nueva));
        u.setIntentosFallidos(0);
        u.setBloqueadoHasta(null);
        usuarios.save(u);
        t.setUsado(true);
        tokens.save(t);
        auditoria.registrar(u.getCorreo(), u.getRol().name(), "Cambiar contraseña", u.getCorreo(), "ÉXITO");
        return errores;
    }
}
