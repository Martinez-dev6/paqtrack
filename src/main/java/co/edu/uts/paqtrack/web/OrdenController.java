package co.edu.uts.paqtrack.web;

import co.edu.uts.paqtrack.dominio.ReglaNegocioException;
import co.edu.uts.paqtrack.dominio.ReglasOrden;
import co.edu.uts.paqtrack.modelo.EstadoOrden;
import co.edu.uts.paqtrack.modelo.Orden;
import co.edu.uts.paqtrack.servicio.OrdenService;
import co.edu.uts.paqtrack.servicio.PaqueteService;
import jakarta.validation.Valid;
import java.util.Locale;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** HU-05, HU-06, HU-09 y la vista de la orden de HU-08. */
@Controller
public class OrdenController {

    private final OrdenService ordenes;
    private final PaqueteService paquetes;

    public OrdenController(OrdenService ordenes, PaqueteService paquetes) {
        this.ordenes = ordenes;
        this.paquetes = paquetes;
    }

    @GetMapping("/ordenes")
    public String listar(@RequestParam(required = false) String codigo,
                         @RequestParam(required = false) EstadoOrden estado,
                         Model modelo) {
        modelo.addAttribute("ordenes", ordenes.buscar(codigo, estado));
        modelo.addAttribute("estados", EstadoOrden.values());
        modelo.addAttribute("codigo", codigo);
        modelo.addAttribute("estado", estado);
        return "ordenes/lista";
    }

    @GetMapping("/ordenes/nueva")
    public String formulario(Model modelo) {
        modelo.addAttribute("form", new OrdenForm());
        return "ordenes/nueva";
    }

    @PostMapping("/ordenes/nueva")
    public String registrar(@Valid @ModelAttribute("form") OrdenForm form, BindingResult errores,
                            RedirectAttributes redireccion) {
        if (errores.hasErrors()) {
            return "ordenes/nueva";
        }
        Orden orden = ordenes.registrar(form.aOrden());
        redireccion.addFlashAttribute("ok", "Orden " + orden.getCodigo() + " registrada en estado ABIERTA.");
        return "redirect:/ordenes/" + orden.getCodigo();
    }

    @GetMapping("/ordenes/{codigo}")
    public String detalle(@PathVariable String codigo, Model modelo) {
        Orden orden = ordenes.obtener(codigo);
        modelo.addAttribute("orden", orden);
        modelo.addAttribute("paquetes", paquetes.deOrden(orden.getCodigo()));
        modelo.addAttribute("siguienteEstado", ReglasOrden.siguiente(orden.getEstado()).orElse(null));
        modelo.addAttribute("sinEntregar", ordenes.paquetesSinEntregar(orden.getCodigo()));
        return "ordenes/detalle";
    }

    /** HU-09. SeguridadConfig solo deja pasar al Jefe de operaciones y al Administrador. */
    @PostMapping("/ordenes/{codigo}/estado")
    public String cambiarEstado(@PathVariable String codigo, @RequestParam(required = false) EstadoOrden nuevo,
                                RedirectAttributes redireccion) {
        try {
            Orden orden = ordenes.cambiarEstado(codigo, nuevo);
            redireccion.addFlashAttribute("ok", "La orden " + orden.getCodigo() + " quedó " + orden.getEstado() + ".");
        } catch (ReglaNegocioException e) {
            redireccion.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/ordenes/" + codigo.trim().toUpperCase(Locale.ROOT);
    }
}
