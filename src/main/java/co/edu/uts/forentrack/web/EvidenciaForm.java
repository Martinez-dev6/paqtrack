package co.edu.uts.forentrack.web;

import co.edu.uts.forentrack.modelo.TipoEvidencia;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import org.springframework.format.annotation.DateTimeFormat;

/** BR-FT-22. */
public class EvidenciaForm {

    @NotNull(message = "Selecciona el tipo de evidencia")
    private TipoEvidencia tipo;

    @NotBlank(message = "La descripción es obligatoria")
    @Size(min = 5, max = 1000, message = "La descripción debe tener entre 5 y 1000 caracteres")
    private String descripcion;

    @NotNull(message = "La fecha y hora de recolección son obligatorias")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime fechaRecoleccion;

    public TipoEvidencia getTipo() { return tipo; }
    public void setTipo(TipoEvidencia tipo) { this.tipo = tipo; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion == null ? null : descripcion.trim(); }
    public LocalDateTime getFechaRecoleccion() { return fechaRecoleccion; }
    public void setFechaRecoleccion(LocalDateTime fechaRecoleccion) { this.fechaRecoleccion = fechaRecoleccion; }
}
