package co.edu.uts.forentrack.util;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import org.springframework.stereotype.Component;

/** Formatea fechas en hora de Colombia. En las vistas se usa como ${@fechas.formatear(...)}. */
@Component("fechas")
public class Fechas {

    public static final ZoneId ZONA = ZoneId.of("America/Bogota");
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public String formatear(Instant instante) {
        return instante == null ? "" : FORMATO.format(instante.atZone(ZONA));
    }

    public String formatear(LocalDateTime fechaHora) {
        return fechaHora == null ? "" : FORMATO.format(fechaHora);
    }
}
