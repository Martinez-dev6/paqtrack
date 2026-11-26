package co.edu.uts.forentrack.web;

import co.edu.uts.forentrack.modelo.Rol;
import co.edu.uts.forentrack.servicio.ReglaNegocioException;
import co.edu.uts.forentrack.servicio.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** HU-03. Solo el Administrador entra aqui (ver SeguridadConfig). */
@Controller
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService usuarios;
    private final boolean entornoPruebas;

    public UsuarioController(UsuarioService usuarios,
                             @Value("${forentrack.entorno-pruebas:true}") boolean entornoPruebas) {
        this.usuarios = usuarios;
        this.entornoPruebas = entornoPruebas;
    }

    @ModelAttribute("roles")
    public Rol[] roles() {
        return Rol.values();
    }

    @GetMapping
    public String listar(Model modelo) {
        modelo.addAttribute("usuarios", usuarios.listar());
        return "usuarios/lista";
    }

    @GetMapping("/nuevo")
    public String formulario(Model modelo) {
        modelo.addAttribute("form", new UsuarioForm());
        return "usuarios/nuevo";
    }

    @PostMapping("/nuevo")
    public String crear(@Valid @ModelAttribute("form") UsuarioForm form, BindingResult errores,
                        RedirectAttributes redireccion) {
        if (errores.hasErrors()) {
            return "usuarios/nuevo";
        }
        try {
            String enlace = usuarios.crear(form.getNombre(), form.getCorreo(), form.getRol());
            redireccion.addFlashAttribute("ok", "Usuario creado. Se envió a " + form.getCorreo()
                    + " un enlace para definir la contraseña.");
            if (entornoPruebas) {
                redireccion.addFlashAttribute("enlacePruebas", enlace);
            }
            return "redirect:/usuarios";
        } catch (ReglaNegocioException e) {
            errores.rejectValue("correo", "duplicado", e.getMessage());
            return "usuarios/nuevo";
        }
    }

    @PostMapping("/{id}/desactivar")
    public String desactivar(@PathVariable String id, Authentication auth, RedirectAttributes redireccion) {
        try {
            usuarios.desactivar(id, auth.getName());
            redireccion.addFlashAttribute("ok", "Cuenta desactivada y sesiones cerradas.");
        } catch (ReglaNegocioException e) {
            redireccion.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/usuarios";
    }

    @PostMapping("/{id}/activar")
    public String activar(@PathVariable String id, RedirectAttributes redireccion) {
        usuarios.activar(id);
        redireccion.addFlashAttribute("ok", "Cuenta activada.");
        return "redirect:/usuarios";
    }
}
