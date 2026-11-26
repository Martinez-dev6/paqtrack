package co.edu.uts.paqtrack.web;

import co.edu.uts.paqtrack.modelo.Rol;
import co.edu.uts.paqtrack.modelo.Usuario;
import co.edu.uts.paqtrack.repositorio.AuditoriaRepository;
import co.edu.uts.paqtrack.repositorio.TokenContrasenaRepository;
import co.edu.uts.paqtrack.repositorio.UsuarioRepository;
import co.edu.uts.paqtrack.util.CorreoSimulado;
import co.edu.uts.paqtrack.util.Correos;
import co.edu.uts.paqtrack.util.Sesion;
import jakarta.validation.Valid;
import java.time.Instant;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.session.SessionInformation;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** HU-03: el Administrador crea usuarios con uno de los 9 roles y desactiva cuentas. */
@Controller
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioRepository usuarios;
    private final TokenContrasenaRepository tokens;
    private final AuditoriaRepository auditoria;
    private final PasswordEncoder codificador;
    private final SessionRegistry sesiones;
    private final boolean entornoPruebas;
    private final String urlBase;

    public UsuarioController(UsuarioRepository usuarios, TokenContrasenaRepository tokens,
                             AuditoriaRepository auditoria, PasswordEncoder codificador, SessionRegistry sesiones,
                             @Value("${paqtrack.entorno-pruebas:true}") boolean entornoPruebas,
                             @Value("${paqtrack.url-base}") String urlBase) {
        this.usuarios = usuarios;
        this.tokens = tokens;
        this.auditoria = auditoria;
        this.codificador = codificador;
        this.sesiones = sesiones;
        this.entornoPruebas = entornoPruebas;
        this.urlBase = urlBase;
    }

    @ModelAttribute("roles")
    public Rol[] roles() {
        return Rol.values();
    }

    @GetMapping
    public String listar(Model modelo) {
        modelo.addAttribute("usuarios", usuarios.findAllByOrderByNombreAsc());
        return "usuarios/lista";
    }

    @GetMapping("/nuevo")
    public String formulario(Model modelo) {
        modelo.addAttribute("form", new UsuarioForm());
        return "usuarios/nuevo";
    }

    /** REQ-PT-010 y REQ-PT-011. Crea la cuenta ACTIVA y envia el enlace para definir la contrasena. */
    @PostMapping("/nuevo")
    @Transactional
    public String crear(@Valid @ModelAttribute("form") UsuarioForm form, BindingResult errores,
                        RedirectAttributes redireccion) {
        Sesion.exigirRol(Rol.ADMINISTRADOR);
        if (errores.hasErrors()) {
            return "usuarios/nuevo";
        }
        String correo = Correos.normalizar(form.getCorreo());
        if (usuarios.existsByCorreo(correo)) {
            auditoria.registrarActual("Crear usuario", correo, "RECHAZO: correo duplicado");
            errores.rejectValue("correo", "duplicado", "El correo ya está registrado");
            return "usuarios/nuevo";
        }
        Usuario u = new Usuario();
        u.setNombre(form.getNombre().trim());
        u.setCorreo(correo);
        u.setRol(form.getRol());
        u.setActivo(true);
        // Contrasena aleatoria que nadie conoce: el usuario define la suya con el enlace.
        u.setContrasenaHash(codificador.encode(UUID.randomUUID().toString()));
        usuarios.save(u);
        String enlace = tokens.crearEnlace(correo, Instant.now(), urlBase);
        CorreoSimulado.enviar(correo, "Bienvenido a PaqTrack", "Tu cuenta fue creada con el rol "
                + form.getRol().getEtiqueta() + ". Define tu contraseña aquí (un solo uso, vence en 30 minutos): " + enlace);
        auditoria.registrarActual("Crear usuario", correo + " (" + form.getRol().name() + ")", "ÉXITO");

        redireccion.addFlashAttribute("ok", "Usuario creado. Se envió a " + correo
                + " un enlace para definir la contraseña.");
        if (entornoPruebas) {
            redireccion.addFlashAttribute("enlacePruebas", enlace);
        }
        return "redirect:/usuarios";
    }

    /** REQ-PT-012 y REQ-PT-013. */
    @PostMapping("/{id}/desactivar")
    @Transactional
    public String desactivar(@PathVariable Long id, RedirectAttributes redireccion) {
        Sesion.exigirRol(Rol.ADMINISTRADOR);
        Usuario u = usuarios.findById(id).orElseThrow(() -> new NoEncontradoException("Usuario no encontrado"));
        if (u.getCorreo().equals(Sesion.correo().orElse(""))) {
            auditoria.registrarActual("Desactivar usuario", u.getCorreo(), "RECHAZO: es su propia cuenta");
            redireccion.addFlashAttribute("error", "No puedes desactivar tu propia cuenta");
            return "redirect:/usuarios";
        }
        u.setActivo(false);
        usuarios.save(u);
        cerrarSesiones(u.getCorreo());
        auditoria.registrarActual("Desactivar usuario", u.getCorreo(), "ÉXITO");
        redireccion.addFlashAttribute("ok", "Cuenta desactivada y sesiones cerradas.");
        return "redirect:/usuarios";
    }

    @PostMapping("/{id}/activar")
    @Transactional
    public String activar(@PathVariable Long id, RedirectAttributes redireccion) {
        Sesion.exigirRol(Rol.ADMINISTRADOR);
        Usuario u = usuarios.findById(id).orElseThrow(() -> new NoEncontradoException("Usuario no encontrado"));
        u.setActivo(true);
        usuarios.save(u);
        auditoria.registrarActual("Activar usuario", u.getCorreo(), "ÉXITO");
        redireccion.addFlashAttribute("ok", "Cuenta activada.");
        return "redirect:/usuarios";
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
