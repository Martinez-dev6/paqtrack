package co.edu.uts.forentrack.web;

import co.edu.uts.forentrack.servicio.RecuperacionService;
import co.edu.uts.forentrack.servicio.ReglaNegocioException;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/** HU-02. */
@Controller
public class RecuperacionController {

    private final RecuperacionService recuperacion;

    public RecuperacionController(RecuperacionService recuperacion) {
        this.recuperacion = recuperacion;
    }

    @GetMapping("/recuperar")
    public String formulario() {
        return "recuperar";
    }

    /** BR-FT-05: la respuesta es la misma exista o no el correo. */
    @PostMapping("/recuperar")
    public String solicitar(@RequestParam(defaultValue = "") String correo) {
        recuperacion.solicitar(correo);
        return "redirect:/recuperar?enviado";
    }

    @GetMapping("/restablecer")
    public String formularioRestablecer(@RequestParam(required = false) String token, Model modelo) {
        modelo.addAttribute("token", token);
        modelo.addAttribute("invalido", recuperacion.buscarVigente(token).isEmpty());
        return "restablecer";
    }

    @PostMapping("/restablecer")
    public String restablecer(@RequestParam(defaultValue = "") String token,
                              @RequestParam(defaultValue = "") String contrasena,
                              @RequestParam(defaultValue = "") String confirmacion,
                              Model modelo) {
        modelo.addAttribute("token", token);
        try {
            List<String> errores = recuperacion.restablecer(token, contrasena, confirmacion);
            if (!errores.isEmpty()) {
                modelo.addAttribute("invalido", false);
                modelo.addAttribute("errores", errores);
                return "restablecer";
            }
            return "redirect:/login?restablecida";
        } catch (ReglaNegocioException e) {
            modelo.addAttribute("invalido", true);
            return "restablecer";
        }
    }
}
