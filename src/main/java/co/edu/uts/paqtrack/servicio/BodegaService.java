package co.edu.uts.paqtrack.servicio;

import co.edu.uts.paqtrack.dominio.ReglaNegocioException;
import co.edu.uts.paqtrack.modelo.Bodega;
import co.edu.uts.paqtrack.modelo.EstadoPaquete;
import co.edu.uts.paqtrack.modelo.Rol;
import co.edu.uts.paqtrack.modelo.TipoBodega;
import co.edu.uts.paqtrack.modelo.Usuario;
import co.edu.uts.paqtrack.repositorio.BodegaRepository;
import co.edu.uts.paqtrack.repositorio.PaqueteRepository;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

/** HU-10: registrar, listar, desactivar y reactivar bodegas. No existe la operacion de borrar (REQ-PT-040). */
@Service
public class BodegaService {

    private final BodegaRepository bodegas;
    private final PaqueteRepository paquetes;
    private final ContadorService contadores;
    private final UsuarioActual usuarioActual;
    private final AuditoriaService auditoria;

    public BodegaService(BodegaRepository bodegas, PaqueteRepository paquetes, ContadorService contadores,
                         UsuarioActual usuarioActual, AuditoriaService auditoria) {
        this.bodegas = bodegas;
        this.paquetes = paquetes;
        this.contadores = contadores;
        this.usuarioActual = usuarioActual;
        this.auditoria = auditoria;
    }

    /** REQ-PT-034. */
    public List<Bodega> listar() {
        return bodegas.findAllByOrderByCodigoAsc();
    }

    public List<Bodega> activas() {
        return bodegas.findByActivaTrueOrderByCodigoAsc();
    }

    public Optional<Bodega> buscar(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            return Optional.empty();
        }
        return bodegas.findByCodigo(codigo.trim().toUpperCase(Locale.ROOT));
    }

    public Bodega obtener(String codigo) {
        return buscar(codigo).orElseThrow(() -> new NoEncontradoException("No existe la bodega " + codigo));
    }

    /**
     * REQ-PT-035 y REQ-PT-036. Los datos ya vienen validados (REQ-PT-037): la unicidad se revisa
     * antes de pedir el consecutivo, asi un rechazo no consume codigo.
     */
    public Bodega registrar(String nombre, String ciudad, TipoBodega tipo) {
        Usuario usuario = usuarioActual.exigirRol(Rol.ADMINISTRADOR, Rol.OPERADOR_BODEGA);
        String nombreLimpio = nombre.trim().replaceAll("\\s+", " ");
        String ciudadLimpia = ciudad.trim().replaceAll("\\s+", " ");
        if (bodegas.existsByNombreNormalizadoAndCiudadNormalizada(Bodega.normalizar(nombreLimpio),
                Bodega.normalizar(ciudadLimpia))) {
            auditoria.registrarActual("Registrar bodega", nombreLimpio + " (" + ciudadLimpia + ")",
                    "RECHAZO: nombre repetido en la ciudad");
            throw new ReglaNegocioException("Ya existe una bodega con ese nombre en " + ciudadLimpia);
        }
        Bodega b = new Bodega();
        b.setCodigo(String.format("BOD-%03d", contadores.siguiente("bodegas")));
        b.setNombre(nombreLimpio);
        b.setCiudad(ciudadLimpia);
        b.setNombreNormalizado(Bodega.normalizar(nombreLimpio));
        b.setCiudadNormalizada(Bodega.normalizar(ciudadLimpia));
        b.setTipo(tipo);
        b.setActiva(true);
        b.setCreadoPor(usuario.getCorreo());
        b.setCreadoEn(Instant.now());
        try {
            bodegas.save(b);
        } catch (DuplicateKeyException e) {
            // Dos usuarios registraron el mismo nombre en la misma ciudad al mismo tiempo.
            throw new ReglaNegocioException("Ya existe una bodega con ese nombre en " + ciudadLimpia);
        }
        auditoria.registrarActual("Registrar bodega", b.getCodigo(), "ÉXITO");
        return b;
    }

    /** BR-PT-35: paquetes guardados en la bodega o en camino hacia ella. */
    public long paquetesEnBodegaOEnCamino(String codigo) {
        return paquetes.countByBodegaCodigoAndEstado(codigo, EstadoPaquete.EN_BODEGA)
                + paquetes.countByBodegaDestinoCodigoAndEstado(codigo, EstadoPaquete.EN_TRASLADO);
    }

    /** REQ-PT-038 y REQ-PT-039. */
    public Bodega desactivar(String codigo) {
        usuarioActual.exigirRol(Rol.ADMINISTRADOR, Rol.OPERADOR_BODEGA);
        Bodega b = obtener(codigo);
        long ocupados = paquetesEnBodegaOEnCamino(b.getCodigo());
        if (ocupados > 0) {
            auditoria.registrarActual("Desactivar bodega", b.getCodigo(), "RECHAZO: tiene " + ocupados + " paquete(s)");
            throw new ReglaNegocioException("La bodega tiene " + ocupados + " paquete(s) en ella o en camino");
        }
        b.setActiva(false);
        bodegas.save(b);
        auditoria.registrarActual("Desactivar bodega", b.getCodigo(), "ÉXITO");
        return b;
    }

    /** SUP-14. */
    public Bodega activar(String codigo) {
        usuarioActual.exigirRol(Rol.ADMINISTRADOR, Rol.OPERADOR_BODEGA);
        Bodega b = obtener(codigo);
        b.setActiva(true);
        bodegas.save(b);
        auditoria.registrarActual("Activar bodega", b.getCodigo(), "ÉXITO");
        return b;
    }
}
