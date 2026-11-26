package co.edu.uts.paqtrack.modelo;

/** BR-PT-22. */
public enum TipoPaquete {
    SOBRE("Sobre"),
    CAJA("Caja"),
    FRAGIL("Frágil");

    private final String etiqueta;

    TipoPaquete(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
