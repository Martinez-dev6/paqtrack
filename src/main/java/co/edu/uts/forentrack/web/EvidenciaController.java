package co.edu.uts.forentrack.web;

import co.edu.uts.forentrack.modelo.Caso;
import co.edu.uts.forentrack.modelo.EstadoCaso;
import co.edu.uts.forentrack.modelo.Evidencia;
import co.edu.uts.forentrack.modelo.TipoEvidencia;
import co.edu.uts.forentrack.servicio.CasoService;
import co.edu.uts.forentrack.servicio.EvidenciaService;
import co.edu.uts.forentrack.servicio.ReglaNegocioException;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** HU-07 y la ficha de HU-08. */
@Controller
public class EvidenciaController {

    private final CasoService casos;
    private final EvidenciaService evidencias;

    public EvidenciaController(CasoService casos, EvidenciaService evidencias) {
        this.casos = casos;
        this.evidencias = evidencias;
    }

    @ModelAttribute("tipos")
    public TipoEvidencia[] tipos() {
        return TipoEvidencia.values();
    }

    @GetMapping("/casos/{codigo}/evidencias/nueva")
    public String formulario(@PathVariable String codigo, Model modelo) {
        Caso caso = casos.obtener(codigo);
        modelo.addAttribute("caso", caso);
        modelo.addAttribute("form", new EvidenciaForm());
        if (caso.getEstado() == EstadoCaso.CERRADO) {
            modelo.addAttribute("error", "El caso está cerrado: no se pueden registrar evidencias");
        }
        return "evidencias/nueva";
    }

    @PostMapping("/casos/{codigo}/evidencias/nueva")
    public String registrar(@PathVariable String codigo,
                            @Valid @ModelAttribute("form") EvidenciaForm form, BindingResult errores,
                            Model modelo, RedirectAttributes redireccion) {
        Caso caso = casos.obtener(codigo);
        modelo.addAttribute("caso", caso);
        if (errores.hasErrors()) {
            return "evidencias/nueva";
        }
        try {
            Evidencia e = evidencias.registrar(caso.getCodigo(), form.getTipo(), form.getDescripcion(),
                    form.getFechaRecoleccion());
            redireccion.addFlashAttribute("ok", "Evidencia " + e.getCodigo() + " registrada en Recepción.");
            return "redirect:/casos/" + caso.getCodigo();
        } catch (ReglaNegocioException ex) {
            modelo.addAttribute("error", ex.getMessage());
            return "evidencias/nueva";
        }
    }

    @GetMapping("/evidencias/{codigo}")
    public String ficha(@PathVariable String codigo, Model modelo) {
        modelo.addAttribute("evidencia", evidencias.obtener(codigo));
        return "evidencias/ficha";
    }
}
