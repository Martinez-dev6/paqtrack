package co.edu.uts.paqtrack.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PreRemove;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;
import java.util.Locale;

/** Bodega o punto de atencion (HU-10). No se borra: se desactiva (BR-PT-34). */
@Entity
@Table(name = "bodegas", uniqueConstraints = @UniqueConstraint(name = "uk_bodega_nombre_ciudad",
        columnNames = {"nombre_normalizado", "ciudad_normalizada"}))
public class Bodega {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Formato BOD-NNN (SUP-11). */
    @Column(nullable = false, unique = true, length = 10)
    private String codigo;

    @Column(nullable = false, length = 80)
    private String nombre;

    @Column(nullable = false, length = 60)
    private String ciudad;

    /** SUP-13: sin mayusculas ni espacios al inicio o al final, para la unicidad por ciudad. */
    @Column(name = "nombre_normalizado", nullable = false, length = 80)
    private String nombreNormalizado;

    @Column(name = "ciudad_normalizada", nullable = false, length = 60)
    private String ciudadNormalizada;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoBodega tipo;

    @Column(nullable = false)
    private boolean activa = true;

    @Column(name = "creado_por", nullable = false, length = 150)
    private String creadoPor;

    @Column(name = "creado_en", nullable = false)
    private Instant creadoEn;

    /** REQ-PT-040: una bodega nunca se borra. */
    @PreRemove
    void impedirBorrado() {
        throw new IllegalStateException("Las bodegas no se borran: se desactivan");
    }

    public static String normalizar(String texto) {
        return texto == null ? "" : texto.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }

    /** Texto corto para listas y para el historial, por ejemplo "BOD-001 · Bodega Central (Bucaramanga)". */
    public String getDescripcionCorta() {
        return codigo + " · " + nombre + " (" + ciudad + ")";
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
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
