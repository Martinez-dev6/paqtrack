package co.edu.uts.forentrack.modelo;

/** BR-FT-22. */
public enum TipoEvidencia {
    FISICA("Física"),
    DOCUMENTAL("Documental"),
    DIGITAL("Digital");

    private final String etiqueta;

    TipoEvidencia(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
