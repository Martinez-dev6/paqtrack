package co.edu.uts.paqtrack.modelo;

/** Los 9 roles de usuario de PaqTrack. */
public enum Rol {
    ADMINISTRADOR("Administrador"),
    ASESOR_SERVICIO("Asesor de servicio"),
    JEFE_OPERACIONES("Jefe de operaciones"),
    RECEPCIONISTA("Recepcionista"),
    OPERADOR_BODEGA("Operador de bodega"),
    COORDINADOR_RUTAS("Coordinador de rutas"),
    MENSAJERO("Mensajero"),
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
