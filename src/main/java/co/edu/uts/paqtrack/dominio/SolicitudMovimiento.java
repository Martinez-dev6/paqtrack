package co.edu.uts.paqtrack.dominio;

import co.edu.uts.paqtrack.modelo.EstadoOrden;
import co.edu.uts.paqtrack.modelo.EstadoPaquete;
import co.edu.uts.paqtrack.modelo.Rol;
import co.edu.uts.paqtrack.modelo.TipoMovimiento;

/**
 * Todo lo que hace falta para decidir si un movimiento es valido (HU-11 y HU-12).
 * Es una clase de dominio pura: no depende de Spring ni de MongoDB (NFR-PT-004).
 */
public class SolicitudMovimiento {

    private final TipoMovimiento tipo;
    private final Rol rol;
    private final EstadoPaquete estadoPaquete;
    private EstadoOrden estadoOrden = EstadoOrden.ABIERTA;
    /** Bodega donde esta el paquete (EN_BODEGA) o de donde salio (EN_TRASLADO). */
    private String bodegaActual;
    private String ubicacionActual;
    /** Solo EN_TRASLADO: bodega hacia la que va el paquete. */
    private String bodegaDestinoTraslado;
    /** Bodega que el usuario eligio para la recepcion o como destino del traslado. */
    private String bodegaElegida;
    private boolean bodegaElegidaActiva;
    private String ubicacionNueva;
    private String recibidoPor;
    private String observacion;

    private SolicitudMovimiento(TipoMovimiento tipo, Rol rol, EstadoPaquete estadoPaquete) {
        this.tipo = tipo;
        this.rol = rol;
        this.estadoPaquete = estadoPaquete;
    }

    public static SolicitudMovimiento de(TipoMovimiento tipo, Rol rol, EstadoPaquete estadoPaquete) {
        return new SolicitudMovimiento(tipo, rol, estadoPaquete);
    }

    public SolicitudMovimiento ordenEn(EstadoOrden estado) {
        this.estadoOrden = estado;
        return this;
    }

    public SolicitudMovimiento paqueteEn(String bodega, String ubicacion) {
        this.bodegaActual = bodega;
        this.ubicacionActual = ubicacion;
        return this;
    }

    public SolicitudMovimiento enTrasladoHacia(String bodegaDestino) {
        this.bodegaDestinoTraslado = bodegaDestino;
        return this;
    }

    public SolicitudMovimiento bodegaElegida(String codigo, boolean activa) {
        this.bodegaElegida = codigo;
        this.bodegaElegidaActiva = activa;
        return this;
    }

    public SolicitudMovimiento ubicacionNueva(String ubicacion) {
        this.ubicacionNueva = ubicacion;
        return this;
    }

    public SolicitudMovimiento recibidoPor(String nombre) {
        this.recibidoPor = nombre;
        return this;
    }

    public SolicitudMovimiento observacion(String texto) {
        this.observacion = texto;
        return this;
    }

    public TipoMovimiento getTipo() { return tipo; }
    public Rol getRol() { return rol; }
    public EstadoPaquete getEstadoPaquete() { return estadoPaquete; }
    public EstadoOrden getEstadoOrden() { return estadoOrden; }
    public String getBodegaActual() { return bodegaActual; }
    public String getUbicacionActual() { return ubicacionActual; }
    public String getBodegaDestinoTraslado() { return bodegaDestinoTraslado; }
    public String getBodegaElegida() { return bodegaElegida; }
    public boolean isBodegaElegidaActiva() { return bodegaElegidaActiva; }
    public String getUbicacionNueva() { return ubicacionNueva; }
    public String getRecibidoPor() { return recibidoPor; }
    public String getObservacion() { return observacion; }
}
