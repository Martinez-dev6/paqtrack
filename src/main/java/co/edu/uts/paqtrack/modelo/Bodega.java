package co.edu.uts.paqtrack.modelo;

import java.time.Instant;
import java.util.Locale;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/** Bodega o punto de atencion (HU-10). No se borra: se desactiva (BR-PT-34). */
@Document(collection = "bodegas")
@CompoundIndex(name = "nombre_unico_por_ciudad", def = "{'nombreNormalizado': 1, 'ciudadNormalizada': 1}", unique = true)
public class Bodega {

    @Id
    private String id;
    /** Formato BOD-NNN (SUP-11). */
    @Indexed(unique = true)
    private String codigo;
    private String nombre;
    private String ciudad;
    /** SUP-13: sin mayusculas ni espacios al inicio o al final, para la unicidad por ciudad. */
    private String nombreNormalizado;
    private String ciudadNormalizada;
    private TipoBodega tipo;
    private boolean activa = true;
    private String creadoPor;
    private Instant creadoEn;

    public static String normalizar(String texto) {
        return texto == null ? "" : texto.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }

    /** Texto corto para listas y para el historial, por ejemplo "BOD-001 · Bodega Central (Bucaramanga)". */
    public String getDescripcionCorta() {
        return codigo + " · " + nombre + " (" + ciudad + ")";
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getCiudad() { return ciudad; }
    public void setCiudad(String ciudad) { this.ciudad = ciudad; }
    public String getNombreNormalizado() { return nombreNormalizado; }
    public void setNombreNormalizado(String nombreNormalizado) { this.nombreNormalizado = nombreNormalizado; }
    public String getCiudadNormalizada() { return ciudadNormalizada; }
    public void setCiudadNormalizada(String ciudadNormalizada) { this.ciudadNormalizada = ciudadNormalizada; }
    public TipoBodega getTipo() { return tipo; }
    public void setTipo(TipoBodega tipo) { this.tipo = tipo; }
    public boolean isActiva() { return activa; }
    public void setActiva(boolean activa) { this.activa = activa; }
    public String getCreadoPor() { return creadoPor; }
    public void setCreadoPor(String creadoPor) { this.creadoPor = creadoPor; }
    public Instant getCreadoEn() { return creadoEn; }
    public void setCreadoEn(Instant creadoEn) { this.creadoEn = creadoEn; }
}
