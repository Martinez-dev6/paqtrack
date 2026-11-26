package co.edu.uts.paqtrack.web;

import co.edu.uts.paqtrack.dominio.ReglaNegocioException;
import co.edu.uts.paqtrack.modelo.Bodega;
import co.edu.uts.paqtrack.modelo.TipoBodega;
import co.edu.uts.paqtrack.servicio.BodegaService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** HU-10. No existe ninguna ruta para borrar bodegas (REQ-PT-040). */
@Controller
@RequestMapping("/bodegas")
public class BodegaController {

    private final BodegaService bodegas;

    public BodegaController(BodegaService bodegas) {
        this.bodegas = bodegas;
    }

    @ModelAttribute("tiposBodega")
    public TipoBodega[] tiposBodega() {
        return TipoBodega.values();
    }

    @GetMapping
    public String listar(Model modelo) {
        modelo.addAttribute("bodegas", bodegas.listar());
        return "bodegas/lista";
    }

    @GetMapping("/nueva")
    public String formulario(Model modelo) {
        modelo.addAttribute("form", new BodegaForm());
        return "bodegas/nueva";
    }

    @PostMapping("/nueva")
    public String registrar(@Valid @ModelAttribute("form") BodegaForm form, BindingResult errores,
                            RedirectAttributes redireccion) {
        if (errores.hasErrors()) {
            return "bodegas/nueva";
        }
        try {
            Bodega b = bodegas.registrar(form.getNombre(), form.getCiudad(), form.getTipo());
            redireccion.addFlashAttribute("ok", "Bodega " + b.getCodigo() + " registrada en estado ACTIVA.");
            return "redirect:/bodegas";
        } catch (ReglaNegocioException e) {
            errores.rejectValue("nombre", "duplicado", e.getMessage());
            return "bodegas/nueva";
        }
    }

    @PostMapping("/{codigo}/desactivar")
    public String desactivar(@PathVariable String codigo, RedirectAttributes redireccion) {
        try {
            Bodega b = bodegas.desactivar(codigo);
            redireccion.addFlashAttribute("ok", "Bodega " + b.getCodigo() + " desactivada.");
        } catch (ReglaNegocioException e) {
            redireccion.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/bodegas";
    }

    @PostMapping("/{codigo}/activar")
    public String activar(@PathVariable String codigo, RedirectAttributes redireccion) {
        Bodega b = bodegas.activar(codigo);
        redireccion.addFlashAttribute("ok", "Bodega " + b.getCodigo() + " activada.");
        return "redirect:/bodegas";
    }
}
