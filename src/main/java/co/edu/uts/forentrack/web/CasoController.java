package co.edu.uts.forentrack.web;

import co.edu.uts.forentrack.modelo.Caso;
import co.edu.uts.forentrack.modelo.EstadoCaso;
import co.edu.uts.forentrack.servicio.CasoService;
import co.edu.uts.forentrack.servicio.EvidenciaService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** HU-05, HU-06 y la vista del caso de HU-08. */
@Controller
public class CasoController {

    private final CasoService casos;
    private final EvidenciaService evidencias;

    public CasoController(CasoService casos, EvidenciaService evidencias) {
        this.casos = casos;
        this.evidencias = evidencias;
    }

    @GetMapping("/casos")
    public String listar(@RequestParam(required = false) String codigo,
                         @RequestParam(required = false) EstadoCaso estado,
                         Model modelo) {
        modelo.addAttribute("casos", casos.buscar(codigo, estado));
        modelo.addAttribute("estados", EstadoCaso.values());
        modelo.addAttribute("codigo", codigo);
        modelo.addAttribute("estado", estado);
        return "casos/lista";
    }

    @GetMapping("/casos/nuevo")
    public String formulario(Model modelo) {
        modelo.addAttribute("form", new CasoForm());
        return "casos/nuevo";
    }

    @PostMapping("/casos/nuevo")
    public String registrar(@Valid @ModelAttribute("form") CasoForm form, BindingResult errores,
                            RedirectAttributes redireccion) {
        if (errores.hasErrors()) {
            return "casos/nuevo";
        }
        Caso caso = casos.registrar(form.getTitulo(), form.getDescripcion());
        redireccion.addFlashAttribute("ok", "Caso " + caso.getCodigo() + " registrado en estado ABIERTO.");
        return "redirect:/casos/" + caso.getCodigo();
    }

    @GetMapping("/casos/{codigo}")
    public String detalle(@PathVariable String codigo, Model modelo) {
        Caso caso = casos.obtener(codigo);
        modelo.addAttribute("caso", caso);
        modelo.addAttribute("evidencias", evidencias.deCaso(caso.getCodigo()));
        return "casos/detalle";
    }
}
