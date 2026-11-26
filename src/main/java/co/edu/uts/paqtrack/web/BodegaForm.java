package co.edu.uts.paqtrack.web;

import co.edu.uts.paqtrack.modelo.TipoBodega;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** BR-PT-32 (SUP-12): nombre de 3 a 80 caracteres, ciudad de 3 a 60 y tipo obligatorio. */
public class BodegaForm {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 3, max = 80, message = "El nombre debe tener entre 3 y 80 caracteres")
    private String nombre;

    @NotBlank(message = "La ciudad es obligatoria")
    @Size(min = 3, max = 60, message = "La ciudad debe tener entre 3 y 60 caracteres")
    private String ciudad;

    @NotNull(message = "El tipo es obligatorio")
    private TipoBodega tipo;

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre == null ? null : nombre.trim(); }
    public String getCiudad() { return ciudad; }
    public void setCiudad(String ciudad) { this.ciudad = ciudad == null ? null : ciudad.trim(); }
    public TipoBodega getTipo() { return tipo; }
    public void setTipo(TipoBodega tipo) { this.tipo = tipo; }
}
