package co.edu.uts.paqtrack.web;

import co.edu.uts.paqtrack.dominio.ReglaNegocioException;
import co.edu.uts.paqtrack.dominio.ReglasMovimiento;
import co.edu.uts.paqtrack.dominio.ReglasOrden;
import co.edu.uts.paqtrack.modelo.Bodega;
import co.edu.uts.paqtrack.modelo.EstadoOrden;
import co.edu.uts.paqtrack.modelo.EstadoPaquete;
import co.edu.uts.paqtrack.modelo.Movimiento;
import co.edu.uts.paqtrack.modelo.Orden;
import co.edu.uts.paqtrack.modelo.Paquete;
import co.edu.uts.paqtrack.modelo.Rol;
import co.edu.uts.paqtrack.modelo.TipoMovimiento;
import co.edu.uts.paqtrack.modelo.TipoPaquete;
import co.edu.uts.paqtrack.modelo.Usuario;
import co.edu.uts.paqtrack.repositorio.AuditoriaRepository;
import co.edu.uts.paqtrack.repositorio.BodegaRepository;
import co.edu.uts.paqtrack.repositorio.ContadorRepository;
import co.edu.uts.paqtrack.repositorio.MovimientoRepository;
import co.edu.uts.paqtrack.repositorio.OrdenRepository;
import co.edu.uts.paqtrack.repositorio.PaqueteRepository;
import co.edu.uts.paqtrack.repositorio.UsuarioRepository;
import co.edu.uts.paqtrack.util.Fechas;
import co.edu.uts.paqtrack.util.Sesion;
import jakarta.validation.Valid;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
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

/** HU-07 (registrar paquete), la ficha de HU-08 y el historial y el rastreo de HU-13. */
@Controller
public class PaqueteController {

    private final OrdenRepository ordenes;
    private final PaqueteRepository paquetes;
    private final MovimientoRepository movimientos;
    private final BodegaRepository bodegas;
    private final UsuarioRepository usuarios;
    private final ContadorRepository contadores;
    private final AuditoriaRepository auditoria;

    public PaqueteController(OrdenRepository ordenes, PaqueteRepository paquetes, MovimientoRepository movimientos,
                             BodegaRepository bodegas, UsuarioRepository usuarios, ContadorRepository contadores,
                             AuditoriaRepository auditoria) {
        this.ordenes = ordenes;
        this.paquetes = paquetes;
        this.movimientos = movimientos;
        this.bodegas = bodegas;
        this.usuarios = usuarios;
        this.contadores = contadores;
        this.auditoria = auditoria;
    }

    @ModelAttribute("tipos")
    public TipoPaquete[] tipos() {
        return TipoPaquete.values();
    }

    @GetMapping("/ordenes/{codigo}/paquetes/nuevo")
    public String formulario(@PathVariable String codigo, Model modelo) {
        Orden orden = obtenerOrden(codigo);
        modelo.addAttribute("orden", orden);
        modelo.addAttribute("form", new PaqueteForm());
        if (orden.getEstado() == EstadoOrden.CERRADA) {
            modelo.addAttribute("error", "La orden está cerrada: no admite paquetes nuevos");
        }
        return "paquetes/nuevo";
    }

    /** REQ-PT-021 a REQ-PT-023, REQ-PT-033 y REQ-PT-056. */
    @PostMapping("/ordenes/{codigo}/paquetes/nuevo")
    @Transactional
    public String registrar(@PathVariable String codigo,
                            @Valid @ModelAttribute("form") PaqueteForm form, BindingResult errores,
                            Model modelo, RedirectAttributes redireccion) {
        Sesion.exigirRol(Rol.ADMINISTRADOR, Rol.ASESOR_SERVICIO, Rol.RECEPCIONISTA);
        Orden orden = obtenerOrden(codigo);
        modelo.addAttribute("orden", orden);
        if (errores.hasErrors()) {
            return "paquetes/nuevo";
        }
        try {
            ReglasOrden.validarRegistroPaquete(orden.getEstado());
            if (form.getFechaRecepcion().isAfter(LocalDateTime.now(Fechas.ZONA))) {
                throw new ReglaNegocioException("La fecha de recepción no puede ser futura");
            }
        } catch (ReglaNegocioException e) {
            auditoria.registrarActual("Registrar paquete", orden.getCodigo(), "RECHAZO: " + e.getMessage());
            modelo.addAttribute("error", e.getMessage());
            return "paquetes/nuevo";
        }
        Usuario registrador = usuarioActual();
        long consecutivo = contadores.siguiente("paquetes-" + orden.getCodigo());

        Paquete p = new Paquete();
        p.setCodigo(String.format("%s-PQ-%03d", orden.getCodigo(), consecutivo));
        p.setOrden(orden);
        p.setTipo(form.getTipo());
        p.setDescripcion(form.getDescripcion().trim());
        p.setPesoKg(form.getPesoKg());
        p.setValorDeclarado(form.getValorDeclarado());
        p.setFechaRecepcion(form.getFechaRecepcion());
        p.setRegistradoPor(registrador.getCorreo());
        p.setRegistradoPorNombre(registrador.getNombre());
        p.setRegistradoEn(Instant.now());
        p.setEstado(EstadoPaquete.REGISTRADO);
        p.setUbicacion(Paquete.UBICACION_INICIAL);
        paquetes.save(p);

        // REQ-PT-056: el historial empieza con el registro en el Mostrador.
        Movimiento registro = new Movimiento();
        registro.setPaquete(p);
        registro.setSecuencia(1);
        registro.setTipo(TipoMovimiento.REGISTRO);
        registro.setEstadoNuevo(EstadoPaquete.REGISTRADO);
        registro.setDestino(ReglasMovimiento.ORIGEN_MOSTRADOR);
        registro.setUsuario(registrador.getCorreo());
        registro.setUsuarioNombre(registrador.getNombre());
        registro.setRol(registrador.getRol());
        registro.setFechaHora(p.getRegistradoEn());
        movimientos.save(registro);

        auditoria.registrarActual("Registrar paquete", p.getCodigo(), "ÉXITO");
        redireccion.addFlashAttribute("ok", "Paquete " + p.getCodigo() + " registrado en el Mostrador.");
        return "redirect:/ordenes/" + orden.getCodigo();
    }

    /** REQ-PT-059 y REQ-PT-060. Va antes de /paquetes/{codigo} para que "rastrear" no se tome como codigo. */
    @GetMapping("/paquetes/rastrear")
    public String rastrear(@RequestParam(required = false) String codigo, Model modelo) {
        Optional<Paquete> encontrado = buscar(codigo);
        if (encontrado.isPresent()) {
            return "redirect:/paquetes/" + encontrado.get().getCodigo();
        }
        modelo.addAttribute("codigo", codigo == null ? "" : codigo.trim());
        return "paquetes/rastrear";
    }

    /** HU-08 y HU-13: ficha de solo lectura con el historial y las acciones que permite la maquina de estados. */
    @GetMapping("/paquetes/{codigo}")
    public String ficha(@PathVariable String codigo, Model modelo) {
        Paquete paquete = buscar(codigo).orElseThrow(() -> new NoEncontradoException("No existe el paquete " + codigo));
        Orden orden = paquete.getOrden();
        // REQ-PT-044: solo las acciones que la maquina de estados permite para este estado y este rol.
        List<TipoMovimiento> permitidos = Sesion.rol()
                .map(rol -> ReglasMovimiento.permitidos(paquete.getEstado(), orden.getEstado(), rol))
                .orElse(List.of());
        List<Bodega> activas = bodegas.findByActivaTrueOrderByCodigoAsc();
        modelo.addAttribute("paquete", paquete);
        modelo.addAttribute("orden", orden);
        modelo.addAttribute("historial", movimientos.findByPaquete_CodigoOrderBySecuenciaAsc(paquete.getCodigo()));
        modelo.addAttribute("permitidos", permitidos);
        modelo.addAttribute("bodegaDestino", paquete.getBodegaDestinoCodigo() == null ? null
                : bodegas.findByCodigo(paquete.getBodegaDestinoCodigo()).orElse(null));
        modelo.addAttribute("bodegasRecepcion", activas);
        modelo.addAttribute("bodegasTraslado", activas.stream()
                .filter(b -> !b.getCodigo().equals(paquete.getBodegaCodigo())).toList());
        return "paquetes/ficha";
    }

    private Optional<Paquete> buscar(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            return Optional.empty();
        }
        return paquetes.findByCodigo(codigo.trim().toUpperCase(Locale.ROOT));
    }

    private Orden obtenerOrden(String codigo) {
        return ordenes.findByCodigo(codigo.trim().toUpperCase(Locale.ROOT))
                .orElseThrow(() -> new NoEncontradoException("No existe la orden " + codigo));
    }

    private Usuario usuarioActual() {
        return Sesion.correo().flatMap(usuarios::findByCorreo)
                .orElseThrow(() -> new ReglaNegocioException("Debes iniciar sesión"));
    }
}
