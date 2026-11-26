package co.edu.uts.forentrack.servicio;

import java.util.ArrayList;
import java.util.List;

/** SUP-04 / REQ-FT-009: minimo 8 caracteres, con mayuscula, minuscula, numero y simbolo. */
public final class PoliticaContrasena {

    public static final int LONGITUD_MINIMA = 8;

    private PoliticaContrasena() {
    }

    /** Devuelve las condiciones que faltan; lista vacia si la contrasena cumple. */
    public static List<String> validar(String contrasena) {
        List<String> faltan = new ArrayList<>();
        String c = contrasena == null ? "" : contrasena;
        if (c.length() < LONGITUD_MINIMA) {
            faltan.add("Debe tener al menos " + LONGITUD_MINIMA + " caracteres");
        }
        if (c.chars().noneMatch(Character::isUpperCase)) {
            faltan.add("Falta una letra mayúscula");
        }
        if (c.chars().noneMatch(Character::isLowerCase)) {
            faltan.add("Falta una letra minúscula");
        }
        if (c.chars().noneMatch(Character::isDigit)) {
            faltan.add("Falta un número");
        }
        if (c.chars().allMatch(Character::isLetterOrDigit)) {
            faltan.add("Falta un símbolo (por ejemplo # $ % &)");
        }
        return faltan;
    }
}
