package co.edu.uts.forentrack.modelo;

/** Los 10 roles de usuario de ForenTrack (Tabla 2 del plan). */
public enum Rol {
    ADMINISTRADOR("Administrador"),
    INVESTIGADOR("Investigador"),
    FISCAL("Fiscal"),
    TECNICO_RECEPCION("Técnico de recepción"),
    CUSTODIO("Custodio"),
    SUPERVISOR_LABORATORIO("Supervisor de laboratorio"),
    PERITO("Perito"),
    ANALISTA_DIGITAL("Analista digital"),
    AUDITOR("Auditor"),
    CONSULTOR("Consultor");

    private final String etiqueta;

    Rol(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
