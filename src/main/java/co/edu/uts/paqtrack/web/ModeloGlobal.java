package co.edu.uts.paqtrack.web;

import co.edu.uts.paqtrack.modelo.Usuario;
import co.edu.uts.paqtrack.repositorio.UsuarioRepository;
import co.edu.uts.paqtrack.util.Sesion;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Datos que usan todas las vistas: franja de pruebas (REQ-PT-029) y usuario de la sesion. */
@ControllerAdvice
public class ModeloGlobal {

    private final UsuarioRepository usuarios;
    private final boolean entornoPruebas;

    public ModeloGlobal(UsuarioRepository usuarios,
                        @Value("${paqtrack.entorno-pruebas:true}") boolean entornoPruebas) {
        this.usuarios = usuarios;
        this.entornoPruebas = entornoPruebas;
    }

    @ModelAttribute("entornoPruebas")
    public boolean entornoPruebas() {
        return entornoPruebas;
    }

    @ModelAttribute("usuarioActual")
    public Usuario usuarioActual() {
        return Sesion.correo().flatMap(usuarios::findByCorreo).orElse(null);
    }
}
