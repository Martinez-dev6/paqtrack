package co.edu.uts.paqtrack.dominio;

import co.edu.uts.paqtrack.modelo.EstadoOrden;
import java.util.Optional;

/**
 * Reglas del estado de la orden de envio (HU-09: BR-PT-27 a BR-PT-29, REQ-PT-030 a REQ-PT-033).
 * Clase de dominio pura, sin Spring ni MongoDB.
 */
public final class ReglasOrden {

    private ReglasOrden() {
    }

    /** BR-PT-27: el unico estado al que puede pasar la orden; vacio si esta CERRADA. */
    public static Optional<EstadoOrden> siguiente(EstadoOrden actual) {
        return switch (actual) {
            case ABIERTA -> Optional.of(EstadoOrden.EN_PROCESO);
            case EN_PROCESO -> Optional.of(EstadoOrden.CERRADA);
            case CERRADA -> Optional.empty();
        };
    }

    /**
     * REQ-PT-031 a REQ-PT-033.
     *
     * @param paquetesSinEntregar paquetes de la orden en un estado distinto de ENTREGADO
     * @throws ReglaNegocioException si el cambio no se permite
     */
    public static void validarCambio(EstadoOrden actual, EstadoOrden nuevo, long paquetesSinEntregar) {
        if (nuevo == null || siguiente(actual).filter(nuevo::equals).isEmpty()) {
            throw new ReglaNegocioException("Cambio de estado no permitido: la orden está " + actual);
        }
        if (nuevo == EstadoOrden.CERRADA && paquetesSinEntregar > 0) {
            throw new ReglaNegocioException("La orden tiene " + paquetesSinEntregar + " paquete(s) sin entregar");
        }
    }

    /** REQ-PT-022 y REQ-PT-033: una orden CERRADA no admite paquetes nuevos. */
    public static void validarRegistroPaquete(EstadoOrden estado) {
        if (estado == EstadoOrden.CERRADA) {
            throw new ReglaNegocioException("La orden está cerrada: no admite paquetes nuevos");
        }
    }
}
