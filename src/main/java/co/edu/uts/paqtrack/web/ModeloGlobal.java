package co.edu.uts.paqtrack.web;

import co.edu.uts.paqtrack.modelo.Usuario;
import co.edu.uts.paqtrack.servicio.UsuarioActual;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Datos que usan todas las vistas: franja de pruebas (REQ-PT-029) y usuario de la sesion. */
@ControllerAdvice
public class ModeloGlobal {

    private final UsuarioActual usuarioActual;
    private final boolean entornoPruebas;

    public ModeloGlobal(UsuarioActual usuarioActual,
                        @Value("${paqtrack.entorno-pruebas:true}") boolean entornoPruebas) {
        this.usuarioActual = usuarioActual;
        this.entornoPruebas = entornoPruebas;
    }

    @ModelAttribute("entornoPruebas")
    public boolean entornoPruebas() {
        return entornoPruebas;
    }

    @ModelAttribute("usuarioActual")
    public Usuario usuarioActual() {
        return usuarioActual.obtener().orElse(null);
    }
}
