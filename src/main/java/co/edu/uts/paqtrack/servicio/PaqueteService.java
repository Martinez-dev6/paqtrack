package co.edu.uts.paqtrack.servicio;

import co.edu.uts.paqtrack.dominio.ReglaNegocioException;
import co.edu.uts.paqtrack.dominio.ReglasMovimiento;
import co.edu.uts.paqtrack.dominio.ReglasOrden;
import co.edu.uts.paqtrack.modelo.EstadoPaquete;
import co.edu.uts.paqtrack.modelo.Movimiento;
import co.edu.uts.paqtrack.modelo.Orden;
import co.edu.uts.paqtrack.modelo.Paquete;
import co.edu.uts.paqtrack.modelo.Rol;
import co.edu.uts.paqtrack.modelo.TipoMovimiento;
import co.edu.uts.paqtrack.modelo.TipoPaquete;
import co.edu.uts.paqtrack.modelo.Usuario;
import co.edu.uts.paqtrack.repositorio.MovimientoRepository;
import co.edu.uts.paqtrack.repositorio.PaqueteRepository;
import co.edu.uts.paqtrack.util.Fechas;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.springframework.stereotype.Service;

/** HU-07 (registrar paquete), HU-08 (consultar paquetes) y el rastreo de HU-13. */
@Service
public class PaqueteService {

    private final PaqueteRepository paquetes;
    private final MovimientoRepository movimientos;
    private final OrdenService ordenes;
    private final ContadorService contadores;
    private final UsuarioActual usuarioActual;
    private final AuditoriaService auditoria;

    public PaqueteService(PaqueteRepository paquetes, MovimientoRepository movimientos, OrdenService ordenes,
                          ContadorService contadores, UsuarioActual usuarioActual, AuditoriaService auditoria) {
        this.paquetes = paquetes;
        this.movimientos = movimientos;
        this.ordenes = ordenes;
        this.contadores = contadores;
        this.usuarioActual = usuarioActual;
        this.auditoria = auditoria;
    }

    /** REQ-PT-021 a REQ-PT-023, REQ-PT-033 y REQ-PT-056. */
    public Paquete registrar(String ordenCodigo, TipoPaquete tipo, String descripcion, BigDecimal pesoKg,
                             Long valorDeclarado, LocalDateTime fechaRecepcion) {
        Usuario registrador = usuarioActual.exigirRol(Rol.ADMINISTRADOR, Rol.ASESOR_SERVICIO, Rol.RECEPCIONISTA);
        Orden orden = ordenes.obtener(ordenCodigo);
        try {
            ReglasOrden.validarRegistroPaquete(orden.getEstado());
        } catch (ReglaNegocioException e) {
            auditoria.registrarActual("Registrar paquete", orden.getCodigo(), "RECHAZO: " + e.getMessage());
            throw e;
        }
        if (fechaRecepcion.isAfter(LocalDateTime.now(Fechas.ZONA))) {
            throw new ReglaNegocioException("La fecha de recepción no puede ser futura");
        }
        long consecutivo = contadores.siguiente("paquetes-" + orden.getCodigo());

        Paquete p = new Paquete();
        p.setCodigo(String.format("%s-PQ-%03d", orden.getCodigo(), consecutivo));
        p.setOrdenCodigo(orden.getCodigo());
        p.setTipo(tipo);
        p.setDescripcion(descripcion.trim());
        p.setPesoKg(pesoKg);
        p.setValorDeclarado(valorDeclarado);
        p.setFechaRecepcion(fechaRecepcion);
        p.setRegistradoPor(registrador.getCorreo());
        p.setRegistradoPorNombre(registrador.getNombre());
        p.setRegistradoEn(Instant.now());
        p.setEstado(EstadoPaquete.REGISTRADO);
        p.setUbicacion(Paquete.UBICACION_INICIAL);
        paquetes.save(p);

        // REQ-PT-056: el historial empieza con el registro en el Mostrador.
        Movimiento registro = new Movimiento();
        registro.setPaqueteCodigo(p.getCodigo());
        registro.setOrdenCodigo(orden.getCodigo());
        registro.setSecuencia(1);
        registro.setTipo(TipoMovimiento.REGISTRO);
        registro.setEstadoNuevo(EstadoPaquete.REGISTRADO);
        registro.setDestino(ReglasMovimiento.ORIGEN_MOSTRADOR);
        registro.setUsuario(registrador.getCorreo());
        registro.setUsuarioNombre(registrador.getNombre());
        registro.setRol(registrador.getRol());
        registro.setFechaHora(p.getRegistradoEn());
        movimientos.insertar(registro);

        auditoria.registrarActual("Registrar paquete", p.getCodigo(), "ÉXITO");
        return p;
    }

    public List<Paquete> deOrden(String ordenCodigo) {
        return paquetes.findByOrdenCodigoOrderByCodigoAsc(ordenCodigo);
    }

    public Paquete obtener(String codigo) {
        return buscar(codigo).orElseThrow(() -> new NoEncontradoException("No existe el paquete " + codigo));
    }

    /** REQ-PT-059: el codigo no distingue mayusculas de minusculas. */
    public Optional<Paquete> buscar(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            return Optional.empty();
        }
        return paquetes.findByCodigo(codigo.trim().toUpperCase(Locale.ROOT));
    }

    /** REQ-PT-057. */
    public List<Movimiento> historial(String paqueteCodigo) {
        return movimientos.findByPaqueteCodigoOrderBySecuenciaAsc(paqueteCodigo);
    }
}
