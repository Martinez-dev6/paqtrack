package co.edu.uts.forentrack.util;

import java.util.Locale;

/** Normaliza correos para que la busqueda no distinga mayusculas ni espacios. */
public final class Correos {

    private Correos() {
    }

    public static String normalizar(String correo) {
        return correo == null ? "" : correo.trim().toLowerCase(Locale.ROOT);
    }
}
