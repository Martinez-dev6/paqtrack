package co.edu.uts.paqtrack.web;

import co.edu.uts.paqtrack.modelo.Bodega;
import co.edu.uts.paqtrack.modelo.EstadoPaquete;
import co.edu.uts.paqtrack.modelo.Rol;
import co.edu.uts.paqtrack.modelo.TipoBodega;
import co.edu.uts.paqtrack.repositorio.AuditoriaRepository;
import co.edu.uts.paqtrack.repositorio.BodegaRepository;
import co.edu.uts.paqtrack.repositorio.ContadorRepository;
import co.edu.uts.paqtrack.repositorio.PaqueteRepository;
import co.edu.uts.paqtrack.util.Sesion;
import jakarta.validation.Valid;
import java.time.Instant;
import java.util.Locale;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** HU-10: registrar, listar, desactivar y reactivar bodegas. No existe ninguna ruta para borrar (REQ-PT-040). */
@Controller
@RequestMapping("/bodegas")
public class BodegaController {

    private final BodegaRepository bodegas;
    private final PaqueteRepository paquetes;
    private final ContadorRepository contadores;
    private final AuditoriaRepository auditoria;

    public BodegaController(BodegaRepository bodegas, PaqueteRepository paquetes, ContadorRepository contadores,
                            AuditoriaRepository auditoria) {
        this.bodegas = bodegas;
        this.paquetes = paquetes;
        this.contadores = contadores;
        this.auditoria = auditoria;
    }

    @ModelAttribute("tiposBodega")
    public TipoBodega[] tiposBodega() {
        return TipoBodega.values();
    }

    /** REQ-PT-034. */
    @GetMapping
    public String listar(Model modelo) {
        modelo.addAttribute("bodegas", bodegas.findAllByOrderByCodigoAsc());
        return "bodegas/lista";
    }

    @GetMapping("/nueva")
    public String formulario(Model modelo) {
        modelo.addAttribute("form", new BodegaForm());
        return "bodegas/nueva";
    }

    /**
     * REQ-PT-035 a REQ-PT-037. La unicidad se revisa antes de pedir el consecutivo,
     * asi un rechazo no consume codigo.
     */
    @PostMapping("/nueva")
    @Transactional
    public String registrar(@Valid @ModelAttribute("form") BodegaForm form, BindingResult errores,
                            RedirectAttributes redireccion) {
        Sesion.exigirRol(Rol.ADMINISTRADOR, Rol.OPERADOR_BODEGA);
        if (errores.hasErrors()) {
            return "bodegas/nueva";
        }
        String nombre = form.getNombre().trim().replaceAll("\\s+", " ");
        String ciudad = form.getCiudad().trim().replaceAll("\\s+", " ");
        if (bodegas.existsByNombreNormalizadoAndCiudadNormalizada(Bodega.normalizar(nombre), Bodega.normalizar(ciudad))) {
            auditoria.registrarActual("Registrar bodega", nombre + " (" + ciudad + ")",
                    "RECHAZO: nombre repetido en la ciudad");
            errores.rejectValue("nombre", "duplicado", "Ya existe una bodega con ese nombre en " + ciudad);
            return "bodegas/nueva";
        }
        Bodega b = new Bodega();
        b.setCodigo(String.format("BOD-%03d", contadores.siguiente("bodegas")));
        b.setNombre(nombre);
        b.setCiudad(ciudad);
        b.setNombreNormalizado(Bodega.normalizar(nombre));
        b.setCiudadNormalizada(Bodega.normalizar(ciudad));
        b.setTipo(form.getTipo());
        b.setActiva(true);
        b.setCreadoPor(Sesion.correo().orElse("-"));
        b.setCreadoEn(Instant.now());
        bodegas.save(b);
        auditoria.registrarActual("Registrar bodega", b.getCodigo(), "ÉXITO");
        redireccion.addFlashAttribute("ok", "Bodega " + b.getCodigo() + " registrada en estado ACTIVA.");
        return "redirect:/bodegas";
    }

    /** REQ-PT-038 y REQ-PT-039 (BR-PT-35: no se desactiva con paquetes en ella o en camino). */
    @PostMapping("/{codigo}/desactivar")
    @Transactional
    public String desactivar(@PathVariable String codigo, RedirectAttributes redireccion) {
        Sesion.exigirRol(Rol.ADMINISTRADOR, Rol.OPERADOR_BODEGA);
        Bodega b = obtener(codigo);
        long ocupados = paquetes.countByBodegaCodigoAndEstado(b.getCodigo(), EstadoPaquete.EN_BODEGA)
                + paquetes.countByBodegaDestinoCodigoAndEstado(b.getCodigo(), EstadoPaquete.EN_TRASLADO);
        if (ocupados > 0) {
            auditoria.registrarActual("Desactivar bodega", b.getCodigo(), "RECHAZO: tiene " + ocupados + " paquete(s)");
            redireccion.addFlashAttribute("error", "La bodega tiene " + ocupados + " paquete(s) en ella o en camino");
            return "redirect:/bodegas";
        }
        b.setActiva(false);
        bodegas.save(b);
        auditoria.registrarActual("Desactivar bodega", b.getCodigo(), "ÉXITO");
        redireccion.addFlashAttribute("ok", "Bodega " + b.getCodigo() + " desactivada.");
        return "redirect:/bodegas";
    }

    /** SUP-14. */
    @PostMapping("/{codigo}/activar")
    @Transactional
    public String activar(@PathVariable String codigo, RedirectAttributes redireccion) {
        Sesion.exigirRol(Rol.ADMINISTRADOR, Rol.OPERADOR_BODEGA);
        Bodega b = obtener(codigo);
        b.setActiva(true);
        bodegas.save(b);
        auditoria.registrarActual("Activar bodega", b.getCodigo(), "ÉXITO");
        redireccion.addFlashAttribute("ok", "Bodega " + b.getCodigo() + " activada.");
        return "redirect:/bodegas";
    }

    private Bodega obtener(String codigo) {
        return bodegas.findByCodigo(codigo.trim().toUpperCase(Locale.ROOT))
                .orElseThrow(() -> new NoEncontradoException("No existe la bodega " + codigo));
    }
}
