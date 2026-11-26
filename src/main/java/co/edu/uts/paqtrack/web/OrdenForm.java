package co.edu.uts.paqtrack.web;

import co.edu.uts.paqtrack.modelo.Orden;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** BR-PT-14 y SUP-09 del Sprint 1: datos del remitente y del destinatario. */
public class OrdenForm {

    @NotBlank(message = "El nombre del remitente es obligatorio")
    @Size(min = 3, max = 100, message = "El nombre del remitente debe tener entre 3 y 100 caracteres")
    private String remitenteNombre;

    @NotBlank(message = "El teléfono del remitente es obligatorio")
    @Pattern(regexp = "[0-9]{7,10}", message = "El teléfono debe tener entre 7 y 10 dígitos, sin espacios")
    private String remitenteTelefono;

    @NotBlank(message = "El nombre del destinatario es obligatorio")
    @Size(min = 3, max = 100, message = "El nombre del destinatario debe tener entre 3 y 100 caracteres")
    private String destinatarioNombre;

    @NotBlank(message = "La dirección del destinatario es obligatoria")
    @Size(min = 5, max = 150, message = "La dirección debe tener entre 5 y 150 caracteres")
    private String destinatarioDireccion;

    @NotBlank(message = "La ciudad del destinatario es obligatoria")
    @Size(min = 3, max = 60, message = "La ciudad debe tener entre 3 y 60 caracteres")
    private String destinatarioCiudad;

    @NotBlank(message = "El teléfono del destinatario es obligatorio")
    @Pattern(regexp = "[0-9]{7,10}", message = "El teléfono debe tener entre 7 y 10 dígitos, sin espacios")
    private String destinatarioTelefono;

    @Size(max = 500, message = "Las observaciones admiten máximo 500 caracteres")
    private String observaciones;

    public Orden aOrden() {
        Orden o = new Orden();
        o.setRemitenteNombre(remitenteNombre);
        o.setRemitenteTelefono(remitenteTelefono);
        o.setDestinatarioNombre(destinatarioNombre);
        o.setDestinatarioDireccion(destinatarioDireccion);
        o.setDestinatarioCiudad(destinatarioCiudad);
        o.setDestinatarioTelefono(destinatarioTelefono);
        o.setObservaciones(observaciones == null || observaciones.isBlank() ? null : observaciones);
        return o;
    }

    private static String limpiar(String texto) {
        return texto == null ? null : texto.trim();
    }

    public String getRemitenteNombre() { return remitenteNombre; }
    public void setRemitenteNombre(String v) { this.remitenteNombre = limpiar(v); }
    public String getRemitenteTelefono() { return remitenteTelefono; }
    public void setRemitenteTelefono(String v) { this.remitenteTelefono = limpiar(v); }
    public String getDestinatarioNombre() { return destinatarioNombre; }
    public void setDestinatarioNombre(String v) { this.destinatarioNombre = limpiar(v); }
    public String getDestinatarioDireccion() { return destinatarioDireccion; }
    public void setDestinatarioDireccion(String v) { this.destinatarioDireccion = limpiar(v); }
    public String getDestinatarioCiudad() { return destinatarioCiudad; }
    public void setDestinatarioCiudad(String v) { this.destinatarioCiudad = limpiar(v); }
    public String getDestinatarioTelefono() { return destinatarioTelefono; }
    public void setDestinatarioTelefono(String v) { this.destinatarioTelefono = limpiar(v); }
    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String v) { this.observaciones = limpiar(v); }
}
