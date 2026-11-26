package co.edu.uts.forentrack.servicio;

import co.edu.uts.forentrack.modelo.Caso;
import co.edu.uts.forentrack.modelo.EstadoCaso;
import co.edu.uts.forentrack.modelo.Evidencia;
import co.edu.uts.forentrack.modelo.TipoEvidencia;
import co.edu.uts.forentrack.modelo.Usuario;
import co.edu.uts.forentrack.repositorio.EvidenciaRepository;
import co.edu.uts.forentrack.util.Fechas;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;

/** HU-07 (registrar evidencia) y HU-08 (consultar evidencias). */
@Service
public class EvidenciaService {

    private final EvidenciaRepository evidencias;
    private final CasoService casos;
    private final ContadorService contadores;
    private final UsuarioActual usuarioActual;
    private final AuditoriaService auditoria;

    public EvidenciaService(EvidenciaRepository evidencias, CasoService casos, ContadorService contadores,
                            UsuarioActual usuarioActual, AuditoriaService auditoria) {
        this.evidencias = evidencias;
        this.casos = casos;
        this.contadores = contadores;
        this.usuarioActual = usuarioActual;
        this.auditoria = auditoria;
    }

    /** REQ-FT-021 a REQ-FT-023. */
    public Evidencia registrar(String casoCodigo, TipoEvidencia tipo, String descripcion,
                               LocalDateTime fechaRecoleccion) {
        Caso caso = casos.obtener(casoCodigo);
        if (caso.getEstado() == EstadoCaso.CERRADO) {
            auditoria.registrarActual("Registrar evidencia", caso.getCodigo(), "RECHAZO: caso cerrado");
            throw new ReglaNegocioException("El caso está cerrado: no se pueden registrar evidencias");
        }
        if (fechaRecoleccion.isAfter(LocalDateTime.now(Fechas.ZONA))) {
            throw new ReglaNegocioException("La fecha de recolección no puede ser futura");
        }
        Usuario registrador = usuarioActual.obtener()
                .orElseThrow(() -> new ReglaNegocioException("Debes iniciar sesión"));
        long consecutivo = contadores.siguiente("evidencias-" + caso.getCodigo());

        Evidencia e = new Evidencia();
        e.setCodigo(String.format("%s-EV-%03d", caso.getCodigo(), consecutivo));
        e.setCasoCodigo(caso.getCodigo());
        e.setTipo(tipo);
        e.setDescripcion(descripcion.trim());
        e.setFechaRecoleccion(fechaRecoleccion);
        e.setRegistradoPor(registrador.getCorreo());
        e.setRegistradoPorNombre(registrador.getNombre());
        e.setRegistradoEn(Instant.now());
        e.setEstado(Evidencia.ESTADO_INICIAL);
        e.setUbicacion(Evidencia.UBICACION_INICIAL);
        evidencias.save(e);
        auditoria.registrarActual("Registrar evidencia", e.getCodigo(), "ÉXITO");
        return e;
    }

    public List<Evidencia> deCaso(String casoCodigo) {
        return evidencias.findByCasoCodigoOrderByCodigoAsc(casoCodigo);
    }

    public Evidencia obtener(String codigo) {
        return evidencias.findByCodigo(codigo.trim().toUpperCase(Locale.ROOT))
                .orElseThrow(() -> new NoEncontradoException("No existe la evidencia " + codigo));
    }
}
