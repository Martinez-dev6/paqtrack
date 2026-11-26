package co.edu.uts.forentrack.servicio;

import co.edu.uts.forentrack.modelo.Caso;
import co.edu.uts.forentrack.modelo.EstadoCaso;
import co.edu.uts.forentrack.modelo.Usuario;
import co.edu.uts.forentrack.repositorio.CasoRepository;
import co.edu.uts.forentrack.util.Fechas;
import java.time.Instant;
import java.time.Year;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;

/** HU-05 (registrar caso) y HU-06 (buscar casos). */
@Service
public class CasoService {

    private final CasoRepository casos;
    private final ContadorService contadores;
    private final UsuarioActual usuarioActual;
    private final AuditoriaService auditoria;

    public CasoService(CasoRepository casos, ContadorService contadores,
                       UsuarioActual usuarioActual, AuditoriaService auditoria) {
        this.casos = casos;
        this.contadores = contadores;
        this.usuarioActual = usuarioActual;
        this.auditoria = auditoria;
    }

    /** REQ-FT-016. Los datos ya vienen validados (REQ-FT-017), asi no se gasta un codigo en vano. */
    public Caso registrar(String titulo, String descripcion) {
        int anio = Year.now(Fechas.ZONA).getValue();
        long consecutivo = contadores.siguiente("caso-" + anio);
        Usuario creador = usuarioActual.obtener()
                .orElseThrow(() -> new ReglaNegocioException("Debes iniciar sesión"));

        Caso c = new Caso();
        c.setCodigo(String.format("CASO-%d-%04d", anio, consecutivo));
        c.setTitulo(titulo.trim());
        c.setDescripcion(descripcion.trim());
        c.setEstado(EstadoCaso.ABIERTO);
        c.setCreadoPor(creador.getCorreo());
        c.setCreadoPorNombre(creador.getNombre());
        c.setCreadoEn(Instant.now());
        casos.save(c);
        auditoria.registrarActual("Registrar caso", c.getCodigo(), "ÉXITO");
        return c;
    }

    /** REQ-FT-018 a REQ-FT-020. */
    public List<Caso> buscar(String codigo, EstadoCaso estado) {
        if (codigo != null && !codigo.isBlank()) {
            return casos.findByCodigo(codigo.trim().toUpperCase(Locale.ROOT)).map(List::of).orElse(List.of());
        }
        if (estado != null) {
            return casos.findByEstadoOrderByCreadoEnDesc(estado);
        }
        return casos.findAllByOrderByCreadoEnDesc();
    }

    public Caso obtener(String codigo) {
        return casos.findByCodigo(codigo.trim().toUpperCase(Locale.ROOT))
                .orElseThrow(() -> new NoEncontradoException("No existe el caso " + codigo));
    }
}
