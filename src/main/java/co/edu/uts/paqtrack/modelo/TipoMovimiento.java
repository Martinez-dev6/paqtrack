package co.edu.uts.paqtrack.modelo;

/** Tipos de evento del historial del paquete (HU-12 y HU-13). REGISTRO lo crea el sistema (REQ-PT-056). */
public enum TipoMovimiento {
    REGISTRO("Registro", "registro"),
    RECEPCION("Recepción", "recepcion"),
    ALMACENAMIENTO("Almacenamiento", "almacenamiento"),
    TRASLADO("Traslado", "traslado"),
    DESPACHO("Despacho a ruta", "despacho"),
    ENTREGA("Entrega", "entrega");

    private final String etiqueta;
    /** Parte de la URL: /paquetes/{codigo}/movimientos/{ruta}. */
    private final String ruta;

    TipoMovimiento(String etiqueta, String ruta) {
        this.etiqueta = etiqueta;
        this.ruta = ruta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public String getRuta() {
        return ruta;
    }

    public static TipoMovimiento desdeRuta(String ruta) {
        for (TipoMovimiento t : values()) {
            if (t != REGISTRO && t.ruta.equalsIgnoreCase(ruta)) {
                return t;
            }
        }
        return null;
    }
}
