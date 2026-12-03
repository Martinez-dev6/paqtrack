package co.edu.uts.paqtrack.web;

import co.edu.uts.paqtrack.dominio.ReglaNegocioException;
import co.edu.uts.paqtrack.dominio.ReglasOrden;
import co.edu.uts.paqtrack.externo.ApiColombia;
import co.edu.uts.paqtrack.modelo.EstadoOrden;
import co.edu.uts.paqtrack.modelo.EstadoPaquete;
import co.edu.uts.paqtrack.modelo.Orden;
import co.edu.uts.paqtrack.modelo.Rol;
import co.edu.uts.paqtrack.modelo.Usuario;
import co.edu.uts.paqtrack.repositorio.AuditoriaRepository;
import co.edu.uts.paqtrack.repositorio.ContadorRepository;
import co.edu.uts.paqtrack.repositorio.OrdenRepository;
import co.edu.uts.paqtrack.repositorio.PaqueteRepository;
import co.edu.uts.paqtrack.repositorio.UsuarioRepository;
import co.edu.uts.paqtrack.util.Fechas;
import co.edu.uts.paqtrack.util.Sesion;
import jakarta.validation.Valid;
import java.time.Instant;
import java.time.Year;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** HU-05 (registrar orden), HU-06 (buscar), HU-09 (cambiar estado) y la vista de la orden de HU-08. */
@Controller
public class OrdenController {

    private final OrdenRepository ordenes;
    private final PaqueteRepository paquetes;
    private final UsuarioRepository usuarios;
    private final ContadorRepository contadores;
    private final AuditoriaRepository auditoria;
    private final ApiColombia apiColombia;

    public OrdenController(OrdenRepository ordenes, PaqueteRepository paquetes, UsuarioRepository usuarios,
                           ContadorRepository contadores, AuditoriaRepository auditoria,
                           ApiColombia apiColombia) {
        this.apiColombia = apiColombia;
        this.ordenes = ordenes;
        this.paquetes = paquetes;
        this.usuarios = usuarios;
        this.contadores = contadores;
        this.auditoria = auditoria;
    }

    /** REQ-PT-018 a REQ-PT-020. */
    @GetMapping("/ordenes")
    public String listar(@RequestParam(required = false) String codigo,
                         @RequestParam(required = false) EstadoOrden estado,
                         Model modelo) {
        List<Orden> resultado;
        if (codigo != null && !codigo.isBlank()) {
            resultado = ordenes.findByCodigo(codigo.trim().toUpperCase(Locale.ROOT)).map(List::of).orElse(List.of());
        } else if (estado != null) {
            resultado = ordenes.findByEstadoOrderByCreadoEnDesc(estado);
        } else {
            resultado = ordenes.findAllByOrderByCreadoEnDesc();
        }
        modelo.addAttribute("ordenes", resultado);
        modelo.addAttribute("estados", EstadoOrden.values());
        modelo.addAttribute("codigo", codigo);
        modelo.addAttribute("estado", estado);
        return "ordenes/lista";
    }

    @GetMapping("/ordenes/nueva")
    public String formulario(Model modelo) {
        modelo.addAttribute("form", new OrdenForm());
        modelo.addAttribute("ciudades", apiColombia.ciudades());
        return "ordenes/nueva";
    }

    /** REQ-PT-016. Los datos ya vienen validados (REQ-PT-017), asi no se gasta un codigo en vano. */
    @PostMapping("/ordenes/nueva")
    @Transactional
    public String registrar(@Valid @ModelAttribute("form") OrdenForm form, BindingResult errores,
                            Model modelo, RedirectAttributes redireccion) {
        Sesion.exigirRol(Rol.ADMINISTRADOR, Rol.ASESOR_SERVICIO, Rol.JEFE_OPERACIONES);
        validarCiudad(form, errores);
        if (errores.hasErrors()) {
            modelo.addAttribute("ciudades", apiColombia.ciudades());
            return "ordenes/nueva";
        }
        Usuario creador = usuarioActual();
        int anio = Year.now(Fechas.ZONA).getValue();
        long consecutivo = contadores.siguiente("orden-" + anio);

        Orden orden = form.aOrden();
        orden.setCodigo(String.format("ORD-%d-%04d", anio, consecutivo));
        orden.setEstado(EstadoOrden.ABIERTA);
        orden.setCreadoPor(creador.getCorreo());
        orden.setCreadoPorNombre(creador.getNombre());
        orden.setCreadoEn(Instant.now());
        ordenes.save(orden);
        auditoria.registrarActual("Registrar orden", orden.getCodigo(), "ÉXITO");

        redireccion.addFlashAttribute("ok", "Orden " + orden.getCodigo() + " registrada en estado ABIERTA.");
        return "redirect:/ordenes/" + orden.getCodigo();
    }

    @GetMapping("/ordenes/{codigo}")
    public String detalle(@PathVariable String codigo, Model modelo) {
        Orden orden = obtener(codigo);
        modelo.addAttribute("orden", orden);
        modelo.addAttribute("paquetes", paquetes.findByOrden_CodigoOrderByCodigoAsc(orden.getCodigo()));
        modelo.addAttribute("siguienteEstado", ReglasOrden.siguiente(orden.getEstado()).orElse(null));
        modelo.addAttribute("sinEntregar", sinEntregar(orden));
        return "ordenes/detalle";
    }

    /** HU-09: REQ-PT-030 a REQ-PT-033. SeguridadConfig y Sesion.exigirRol solo dejan al Jefe y al Administrador. */
    @PostMapping("/ordenes/{codigo}/estado")
    @Transactional
    public String cambiarEstado(@PathVariable String codigo, @RequestParam(required = false) EstadoOrden nuevo,
                                RedirectAttributes redireccion) {
        Sesion.exigirRol(Rol.ADMINISTRADOR, Rol.JEFE_OPERACIONES);
        Orden orden = obtener(codigo);
        EstadoOrden anterior = orden.getEstado();
        String objeto = orden.getCodigo() + " (" + anterior + " → " + nuevo + ")";
        try {
            ReglasOrden.validarCambio(anterior, nuevo, sinEntregar(orden));
        } catch (ReglaNegocioException e) {
            auditoria.registrarActual("Cambiar estado de orden", objeto, "RECHAZO: " + e.getMessage());
            redireccion.addFlashAttribute("error", e.getMessage());
            return "redirect:/ordenes/" + orden.getCodigo();
        }
        Usuario usuario = usuarioActual();
        orden.setEstado(nuevo);
        orden.setEstadoCambiadoPor(usuario.getCorreo());
        orden.setEstadoCambiadoPorNombre(usuario.getNombre());
        orden.setEstadoCambiadoEn(Instant.now());
        ordenes.save(orden);
        auditoria.registrarActual("Cambiar estado de orden", objeto, "ÉXITO");
        redireccion.addFlashAttribute("ok", "La orden " + orden.getCodigo() + " quedó " + nuevo + ".");
        return "redirect:/ordenes/" + orden.getCodigo();
    }

    /**
     * CR-003: REQ-PT-066. Con la lista de API Colombia cargada, la ciudad debe estar en ella y se guarda
     * como aparece alli (BR-PT-52). Si la API no respondio, se acepta la ciudad escrita (REQ-PT-067).
     */
    private void validarCiudad(OrdenForm form, BindingResult errores) {
        if (errores.hasFieldErrors("destinatarioCiudad") || apiColombia.ciudades().isEmpty()) {
            return;
        }
        apiColombia.buscar(form.getDestinatarioCiudad()).ifPresentOrElse(form::setDestinatarioCiudad,
                () -> errores.rejectValue("destinatarioCiudad", "ciudad",
                        "Elige una ciudad de la lista oficial de Colombia"));
    }

    private Orden obtener(String codigo) {
        return ordenes.findByCodigo(codigo.trim().toUpperCase(Locale.ROOT))
                .orElseThrow(() -> new NoEncontradoException("No existe la orden " + codigo));
    }

    /** BR-PT-28: cuantos paquetes de la orden no estan ENTREGADO. */
    private long sinEntregar(Orden orden) {
        return paquetes.countByOrden_CodigoAndEstadoNot(orden.getCodigo(), EstadoPaquete.ENTREGADO);
    }

    private Usuario usuarioActual() {
        return Sesion.correo().flatMap(usuarios::findByCorreo)
                .orElseThrow(() -> new ReglaNegocioException("Debes iniciar sesión"));
    }
}
