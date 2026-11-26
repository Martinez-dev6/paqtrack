package co.edu.uts.paqtrack.servicio;

import co.edu.uts.paqtrack.dominio.ReglaNegocioException;
import co.edu.uts.paqtrack.modelo.Rol;
import co.edu.uts.paqtrack.modelo.Usuario;
import co.edu.uts.paqtrack.repositorio.UsuarioRepository;
import co.edu.uts.paqtrack.util.Correos;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.security.core.session.SessionInformation;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/** HU-01 (intentos y bloqueo) y HU-03 (gestion de usuarios). */
@Service
public class UsuarioService {

    /** SUP-01: 5 intentos fallidos seguidos bloquean la cuenta 15 minutos. */
    public static final int MAX_INTENTOS_FALLIDOS = 5;
    public static final Duration DURACION_BLOQUEO = Duration.ofMinutes(15);

    private final UsuarioRepository usuarios;
    private final PasswordEncoder codificador;
    private final RecuperacionService recuperacion;
    private final CorreoService correo;
    private final AuditoriaService auditoria;
    private final SessionRegistry sesiones;

    public UsuarioService(UsuarioRepository usuarios, PasswordEncoder codificador,
                          RecuperacionService recuperacion, CorreoService correo,
                          AuditoriaService auditoria, SessionRegistry sesiones) {
        this.usuarios = usuarios;
        this.codificador = codificador;
        this.recuperacion = recuperacion;
        this.correo = correo;
        this.auditoria = auditoria;
        this.sesiones = sesiones;
    }

    public List<Usuario> listar() {
        return usuarios.findAllByOrderByNombreAsc();
    }

    /**
     * REQ-PT-010 y REQ-PT-011. Crea la cuenta ACTIVA y envia el enlace para definir la contrasena.
     *
     * @return el enlace enviado (solo se muestra en pantalla en el entorno de pruebas)
     */
    public String crear(String nombre, String correoIngresado, Rol rol) {
        String correoNormalizado = Correos.normalizar(correoIngresado);
        if (usuarios.existsByCorreo(correoNormalizado)) {
            auditoria.registrarActual("Crear usuario", correoNormalizado, "RECHAZO: correo duplicado");
            throw new ReglaNegocioException("El correo ya está registrado");
        }
        Usuario u = new Usuario();
        u.setNombre(nombre.trim());
        u.setCorreo(correoNormalizado);
        u.setRol(rol);
        u.setActivo(true);
        // Contrasena aleatoria que nadie conoce: el usuario define la suya con el enlace.
        u.setContrasenaHash(codificador.encode(UUID.randomUUID().toString()));
        usuarios.save(u);
        String enlace = recuperacion.crearEnlace(correoNormalizado, Instant.now());
        correo.enviar(correoNormalizado, "Bienvenido a PaqTrack",
                "Tu cuenta fue creada con el rol " + rol.getEtiqueta()
                        + ". Define tu contraseña aquí (un solo uso, vence en 30 minutos): " + enlace);
        auditoria.registrarActual("Crear usuario", correoNormalizado + " (" + rol.name() + ")", "ÉXITO");
        return enlace;
    }

    /** REQ-PT-012 y REQ-PT-013. */
    public void desactivar(String id, String correoAdministrador) {
        Usuario u = usuarios.findById(id).orElseThrow(() -> new NoEncontradoException("Usuario no encontrado"));
        if (u.getCorreo().equals(correoAdministrador)) {
            auditoria.registrarActual("Desactivar usuario", u.getCorreo(), "RECHAZO: es su propia cuenta");
            throw new ReglaNegocioException("No puedes desactivar tu propia cuenta");
        }
        u.setActivo(false);
        usuarios.save(u);
        cerrarSesiones(u.getCorreo());
        auditoria.registrarActual("Desactivar usuario", u.getCorreo(), "ÉXITO");
    }

    public void activar(String id) {
        Usuario u = usuarios.findById(id).orElseThrow(() -> new NoEncontradoException("Usuario no encontrado"));
        u.setActivo(true);
        usuarios.save(u);
        auditoria.registrarActual("Activar usuario", u.getCorreo(), "ÉXITO");
    }

    /** REQ-PT-004: cuenta los intentos fallidos y bloquea al quinto. */
    public void registrarIntentoFallido(String correoIngresado) {
        usuarios.findByCorreo(Correos.normalizar(correoIngresado)).ifPresent(u -> {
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

    public void registrarInicioExitoso(String correoNormalizado) {
        usuarios.findByCorreo(correoNormalizado).ifPresent(u -> {
            u.setIntentosFallidos(0);
            u.setBloqueadoHasta(null);
            usuarios.save(u);
        });
    }

    private void cerrarSesiones(String correoUsuario) {
        for (Object principal : sesiones.getAllPrincipals()) {
            if (principal instanceof UserDetails detalles && detalles.getUsername().equals(correoUsuario)) {
                for (SessionInformation sesion : sesiones.getAllSessions(principal, false)) {
                    sesion.expireNow();
                }
            }
        }
    }
}
