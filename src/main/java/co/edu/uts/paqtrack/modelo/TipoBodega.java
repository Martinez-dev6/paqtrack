package co.edu.uts.paqtrack.modelo;

/** BR-PT-32. */
public enum TipoBodega {
    BODEGA("Bodega"),
    PUNTO_DE_ATENCION("Punto de atención");

    private final String etiqueta;

    TipoBodega(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
