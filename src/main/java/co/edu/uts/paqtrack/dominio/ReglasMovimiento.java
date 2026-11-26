package co.edu.uts.paqtrack.dominio;

import static co.edu.uts.paqtrack.modelo.EstadoPaquete.EN_BODEGA;
import static co.edu.uts.paqtrack.modelo.EstadoPaquete.EN_RUTA;
import static co.edu.uts.paqtrack.modelo.EstadoPaquete.EN_TRASLADO;
import static co.edu.uts.paqtrack.modelo.EstadoPaquete.ENTREGADO;
import static co.edu.uts.paqtrack.modelo.EstadoPaquete.REGISTRADO;
import static co.edu.uts.paqtrack.modelo.Rol.MENSAJERO;
import static co.edu.uts.paqtrack.modelo.Rol.OPERADOR_BODEGA;
import static co.edu.uts.paqtrack.modelo.TipoMovimiento.ALMACENAMIENTO;
import static co.edu.uts.paqtrack.modelo.TipoMovimiento.DESPACHO;
import static co.edu.uts.paqtrack.modelo.TipoMovimiento.ENTREGA;
import static co.edu.uts.paqtrack.modelo.TipoMovimiento.RECEPCION;
import static co.edu.uts.paqtrack.modelo.TipoMovimiento.TRASLADO;

import co.edu.uts.paqtrack.modelo.EstadoOrden;
import co.edu.uts.paqtrack.modelo.EstadoPaquete;
import co.edu.uts.paqtrack.modelo.Rol;
import co.edu.uts.paqtrack.modelo.TipoMovimiento;
import java.util.List;
import java.util.Optional;

/**
 * Maquina de estados del paquete (BR-PT-40 a BR-PT-46, REQ-PT-044 a REQ-PT-054).
 * Clase de dominio pura, sin Spring ni MongoDB, para probarla con JUnit sin base de datos (NFR-PT-004).
 */
public final class ReglasMovimiento {

    public static final String ORIGEN_MOSTRADOR = "Mostrador";
    public static final String DESTINO_RUTA = "Ruta";
    /** SUP-16. */
    public static final String UBICACION_RECEPCION = "Zona de recepción";
    /** SUP-19. */
    public static final int UBICACION_MIN = 2;
    public static final int UBICACION_MAX = 40;
    /** SUP-23. */
    public static final int RECIBE_MIN = 3;
    public static final int RECIBE_MAX = 100;
    /** SUP-18. */
    public static final int OBSERVACION_MAX = 300;

    /** Una fila de la tabla: desde que estado, que movimiento, quien lo hace y a que estado llega. */
    public record Fila(EstadoPaquete desde, TipoMovimiento movimiento, Rol rol, EstadoPaquete hacia) {
    }

    /** La tabla de la maquina de estados, tal como esta en la especificacion. */
    public static final List<Fila> TABLA = List.of(
            new Fila(REGISTRADO, RECEPCION, OPERADOR_BODEGA, EN_BODEGA),
            new Fila(EN_BODEGA, ALMACENAMIENTO, OPERADOR_BODEGA, EN_BODEGA),
            new Fila(EN_BODEGA, TRASLADO, OPERADOR_BODEGA, EN_TRASLADO),
            new Fila(EN_TRASLADO, RECEPCION, OPERADOR_BODEGA, EN_BODEGA),
            new Fila(EN_BODEGA, DESPACHO, OPERADOR_BODEGA, EN_RUTA),
            new Fila(EN_RUTA, ENTREGA, MENSAJERO, ENTREGADO));

    private ReglasMovimiento() {
    }

    /** BR-PT-41: que rol registra cada movimiento. */
    public static boolean rolAutorizado(TipoMovimiento movimiento, Rol rol) {
        return TABLA.stream().anyMatch(f -> f.movimiento() == movimiento && f.rol() == rol);
    }

    /** REQ-PT-044: movimientos que se ofrecen en la ficha segun el estado del paquete y el rol. */
    public static List<TipoMovimiento> permitidos(EstadoPaquete estado, EstadoOrden estadoOrden, Rol rol) {
        if (estadoOrden == EstadoOrden.CERRADA) {
            return List.of();
        }
        return TABLA.stream()
                .filter(f -> f.desde() == estado && f.rol() == rol)
                .map(Fila::movimiento)
                .toList();
    }

    /** Busca la fila de la tabla; vacio si la combinacion no esta permitida. */
    public static Optional<Fila> fila(EstadoPaquete estado, TipoMovimiento movimiento) {
        return TABLA.stream()
                .filter(f -> f.desde() == estado && f.movimiento() == movimiento)
                .findFirst();
    }

    /**
     * Valida el movimiento completo y devuelve el estado nuevo del paquete.
     *
     * @throws ReglaNegocioException con el mensaje que ve el usuario si algo no se cumple
     */
    public static EstadoPaquete validar(SolicitudMovimiento s) {
        if (!rolAutorizado(s.getTipo(), s.getRol())) {
            throw new ReglaNegocioException("Acceso no autorizado");
        }
        if (s.getEstadoOrden() == EstadoOrden.CERRADA) {
            throw new ReglaNegocioException("La orden está cerrada: no admite movimientos");
        }
        Fila fila = fila(s.getEstadoPaquete(), s.getTipo()).orElseThrow(() ->
                new ReglaNegocioException("Movimiento no permitido: el paquete está " + s.getEstadoPaquete()));
        if (s.getObservacion() != null && s.getObservacion().trim().length() > OBSERVACION_MAX) {
            throw new ReglaNegocioException("La observación admite máximo " + OBSERVACION_MAX + " caracteres");
        }
        switch (s.getTipo()) {
            case RECEPCION -> validarRecepcion(s);
            case ALMACENAMIENTO -> validarAlmacenamiento(s);
            case TRASLADO -> validarTraslado(s);
            case ENTREGA -> validarEntrega(s);
            default -> { }
        }
        return fila.hacia();
    }

    /** BR-PT-37 y BR-PT-38, REQ-PT-043. */
    private static void validarRecepcion(SolicitudMovimiento s) {
        if (vacio(s.getBodegaElegida())) {
            throw new ReglaNegocioException("Selecciona la bodega que recibe el paquete");
        }
        if (s.getEstadoPaquete() == EN_TRASLADO && !s.getBodegaElegida().equals(s.getBodegaDestinoTraslado())) {
            throw new ReglaNegocioException("El paquete va en traslado hacia " + s.getBodegaDestinoTraslado());
        }
        if (!s.isBodegaElegidaActiva()) {
            throw new ReglaNegocioException("La bodega " + s.getBodegaElegida() + " está inactiva");
        }
    }

    /** BR-PT-43, REQ-PT-054. */
    private static void validarAlmacenamiento(SolicitudMovimiento s) {
        String nueva = s.getUbicacionNueva() == null ? "" : s.getUbicacionNueva().trim();
        if (nueva.isEmpty()) {
            throw new ReglaNegocioException("La nueva ubicación es obligatoria");
        }
        if (nueva.length() < UBICACION_MIN || nueva.length() > UBICACION_MAX) {
            throw new ReglaNegocioException("La nueva ubicación debe tener entre " + UBICACION_MIN + " y "
                    + UBICACION_MAX + " caracteres");
        }
        if (s.getUbicacionActual() != null && nueva.equalsIgnoreCase(s.getUbicacionActual().trim())) {
            throw new ReglaNegocioException("La nueva ubicación debe ser distinta de la actual");
        }
    }

    /** BR-PT-44, REQ-PT-051. */
    private static void validarTraslado(SolicitudMovimiento s) {
        if (vacio(s.getBodegaElegida())) {
            throw new ReglaNegocioException("Selecciona la bodega destino");
        }
        if (s.getBodegaElegida().equals(s.getBodegaActual()) || !s.isBodegaElegidaActiva()) {
            throw new ReglaNegocioException("El destino debe ser otra bodega activa");
        }
    }

    /** BR-PT-45, REQ-PT-054. */
    private static void validarEntrega(SolicitudMovimiento s) {
        String nombre = s.getRecibidoPor() == null ? "" : s.getRecibidoPor().trim();
        if (nombre.isEmpty()) {
            throw new ReglaNegocioException("El nombre de quien recibe es obligatorio");
        }
        if (nombre.length() < RECIBE_MIN || nombre.length() > RECIBE_MAX) {
            throw new ReglaNegocioException("El nombre de quien recibe debe tener entre " + RECIBE_MIN + " y "
                    + RECIBE_MAX + " caracteres");
        }
    }

    private static boolean vacio(String texto) {
        return texto == null || texto.isBlank();
    }
}
