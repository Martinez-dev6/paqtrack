package co.edu.uts.paqtrack.web;

import co.edu.uts.paqtrack.dominio.ReglaNegocioException;
import co.edu.uts.paqtrack.modelo.Bodega;
import co.edu.uts.paqtrack.modelo.EstadoOrden;
import co.edu.uts.paqtrack.modelo.Orden;
import co.edu.uts.paqtrack.modelo.Paquete;
import co.edu.uts.paqtrack.modelo.TipoMovimiento;
import co.edu.uts.paqtrack.modelo.TipoPaquete;
import co.edu.uts.paqtrack.servicio.BodegaService;
import co.edu.uts.paqtrack.servicio.MovimientoService;
import co.edu.uts.paqtrack.servicio.OrdenService;
import co.edu.uts.paqtrack.servicio.PaqueteService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** HU-07, la ficha de HU-08, los movimientos de HU-11 y HU-12, y el historial y el rastreo de HU-13. */
@Controller
public class PaqueteController {

    private final OrdenService ordenes;
    private final PaqueteService paquetes;
    private final BodegaService bodegas;
    private final MovimientoService movimientos;

    public PaqueteController(OrdenService ordenes, PaqueteService paquetes, BodegaService bodegas,
                             MovimientoService movimientos) {
        this.ordenes = ordenes;
        this.paquetes = paquetes;
        this.bodegas = bodegas;
        this.movimientos = movimientos;
    }

    @ModelAttribute("tipos")
    public TipoPaquete[] tipos() {
        return TipoPaquete.values();
    }

    @GetMapping("/ordenes/{codigo}/paquetes/nuevo")
    public String formulario(@PathVariable String codigo, Model modelo) {
        Orden orden = ordenes.obtener(codigo);
        modelo.addAttribute("orden", orden);
        modelo.addAttribute("form", new PaqueteForm());
        if (orden.getEstado() == EstadoOrden.CERRADA) {
            modelo.addAttribute("error", "La orden está cerrada: no admite paquetes nuevos");
        }
        return "paquetes/nuevo";
    }

    @PostMapping("/ordenes/{codigo}/paquetes/nuevo")
    public String registrar(@PathVariable String codigo,
                            @Valid @ModelAttribute("form") PaqueteForm form, BindingResult errores,
                            Model modelo, RedirectAttributes redireccion) {
        Orden orden = ordenes.obtener(codigo);
        modelo.addAttribute("orden", orden);
        if (errores.hasErrors()) {
            return "paquetes/nuevo";
        }
        try {
            Paquete p = paquetes.registrar(orden.getCodigo(), form.getTipo(), form.getDescripcion(),
                    form.getPesoKg(), form.getValorDeclarado(), form.getFechaRecepcion());
            redireccion.addFlashAttribute("ok", "Paquete " + p.getCodigo() + " registrado en el Mostrador.");
            return "redirect:/ordenes/" + orden.getCodigo();
        } catch (ReglaNegocioException ex) {
            modelo.addAttribute("error", ex.getMessage());
            return "paquetes/nuevo";
        }
    }

    /** REQ-PT-059 y REQ-PT-060. Va antes de /paquetes/{codigo} para que "rastrear" no se tome como codigo. */
    @GetMapping("/paquetes/rastrear")
    public String rastrear(@RequestParam(required = false) String codigo, Model modelo) {
        Optional<Paquete> encontrado = paquetes.buscar(codigo);
        if (encontrado.isPresent()) {
            return "redirect:/paquetes/" + encontrado.get().getCodigo();
        }
        modelo.addAttribute("codigo", codigo == null ? "" : codigo.trim());
        return "paquetes/rastrear";
    }

    /** HU-08 y HU-13: ficha de solo lectura con el historial y las acciones que permite la maquina de estados. */
    @GetMapping("/paquetes/{codigo}")
    public String ficha(@PathVariable String codigo, Model modelo) {
        Paquete paquete = paquetes.obtener(codigo);
        Orden orden = ordenes.obtener(paquete.getOrdenCodigo());
        List<TipoMovimiento> permitidos = movimientos.permitidos(paquete, orden);
        modelo.addAttribute("paquete", paquete);
        modelo.addAttribute("orden", orden);
        modelo.addAttribute("historial", paquetes.historial(paquete.getCodigo()));
        modelo.addAttribute("permitidos", permitidos);
        modelo.addAttribute("bodegaDestino", bodegas.buscar(paquete.getBodegaDestinoCodigo()).orElse(null));
        List<Bodega> activas = bodegas.activas();
        modelo.addAttribute("bodegasRecepcion", activas);
        modelo.addAttribute("bodegasTraslado", activas.stream()
                .filter(b -> !b.getCodigo().equals(paquete.getBodegaCodigo())).toList());
        return "paquetes/ficha";
    }

    /** HU-11 y HU-12. SeguridadConfig filtra por rol: ENTREGA solo el Mensajero, el resto el Operador de bodega. */
    @PostMapping("/paquetes/{codigo}/movimientos/{ruta}")
    public String registrarMovimiento(@PathVariable String codigo, @PathVariable String ruta,
                                      @RequestParam(required = false) Long version,
                                      @RequestParam(required = false) String bodega,
                                      @RequestParam(required = false) String ubicacion,
                                      @RequestParam(required = false) String recibidoPor,
                                      @RequestParam(required = false) String observacion,
                                      RedirectAttributes redireccion) {
        TipoMovimiento tipo = TipoMovimiento.desdeRuta(ruta);
        try {
            Paquete p = movimientos.registrar(codigo, tipo,
                    new MovimientoService.Datos(version, bodega, ubicacion, recibidoPor, observacion));
            redireccion.addFlashAttribute("ok", "Movimiento " + tipo.getEtiqueta() + " registrado. El paquete quedó "
                    + p.getEstado() + ".");
        } catch (ReglaNegocioException e) {
            redireccion.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/paquetes/" + codigo.trim().toUpperCase(Locale.ROOT);
    }
}
