package co.edu.uts.paqtrack.web;

import co.edu.uts.paqtrack.util.Sesion;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;

/** Pagina de aterrizaje (CR-002), inicio de sesion y panel de inicio de cada rol (HU-04). */
@Controller
public class InicioController {

    /** CR-002: pagina publica que presenta PaqTrack antes de iniciar sesion. */
    @GetMapping("/")
    public String aterrizaje() {
        return "aterrizaje";
    }

    @GetMapping("/login")
    public String login() {
        return Sesion.correo().isPresent() ? "redirect:/inicio" : "login";
    }

    /** Panel con las opciones del rol, despues de iniciar sesion. */
    @GetMapping("/inicio")
    public String inicio() {
        return "inicio";
    }

    @RequestMapping("/acceso-denegado")
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String accesoDenegado() {
        return "acceso-denegado";
    }
}
