package co.edu.uts.paqtrack.web;

import co.edu.uts.paqtrack.modelo.TipoPaquete;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.springframework.format.annotation.DateTimeFormat;

/** BR-PT-22: tipo, contenido, peso (0,1 a 50 kg), valor declarado y fecha-hora de recepcion. */
public class PaqueteForm {

    @NotNull(message = "Selecciona el tipo de paquete")
    private TipoPaquete tipo;

    @NotBlank(message = "La descripción del contenido es obligatoria")
    @Size(min = 5, max = 300, message = "La descripción debe tener entre 5 y 300 caracteres")
    private String descripcion;

    @NotNull(message = "El peso es obligatorio")
    @DecimalMin(value = "0.1", message = "El peso mínimo es 0,1 kg")
    @DecimalMax(value = "50.0", message = "El peso máximo es 50 kg")
    @Digits(integer = 2, fraction = 2, message = "El peso admite máximo 2 decimales")
    private BigDecimal pesoKg;

    @NotNull(message = "El valor declarado es obligatorio")
    @Min(value = 0, message = "El valor declarado no puede ser negativo")
    @Max(value = 100_000_000, message = "El valor declarado máximo es 100.000.000 COP")
    private Long valorDeclarado;

    @NotNull(message = "La fecha y hora de recepción son obligatorias")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime fechaRecepcion;

    public TipoPaquete getTipo() { return tipo; }
    public void setTipo(TipoPaquete tipo) { this.tipo = tipo; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion == null ? null : descripcion.trim(); }
    public BigDecimal getPesoKg() { return pesoKg; }
    public void setPesoKg(BigDecimal pesoKg) { this.pesoKg = pesoKg; }
    public Long getValorDeclarado() { return valorDeclarado; }
    public void setValorDeclarado(Long valorDeclarado) { this.valorDeclarado = valorDeclarado; }
    public LocalDateTime getFechaRecepcion() { return fechaRecepcion; }
    public void setFechaRecepcion(LocalDateTime fechaRecepcion) { this.fechaRecepcion = fechaRecepcion; }
}
