package co.edu.uts.forentrack.modelo;

import java.time.Instant;
import java.time.LocalDateTime;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "evidencias")
public class Evidencia {

    public static final String ESTADO_INICIAL = "REGISTRADA";
    public static final String UBICACION_INICIAL = "Recepción";

    @Id
    private String id;
    /** Formato {codigo del caso}-EV-NNN (SUP-06). */
    @Indexed(unique = true)
    private String codigo;
    @Indexed
    private String casoCodigo;
    private TipoEvidencia tipo;
    private String descripcion;
    private LocalDateTime fechaRecoleccion;
    private String registradoPor;
    private String registradoPorNombre;
    private Instant registradoEn;
    private String estado = ESTADO_INICIAL;
    private String ubicacion = UBICACION_INICIAL;
    /** Solo evidencia digital; se llena en el Sprint 3 (HU-18). */
    private String hashSha256;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getCasoCodigo() { return casoCodigo; }
    public void setCasoCodigo(String casoCodigo) { this.casoCodigo = casoCodigo; }
    public TipoEvidencia getTipo() { return tipo; }
    public void setTipo(TipoEvidencia tipo) { this.tipo = tipo; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public LocalDateTime getFechaRecoleccion() { return fechaRecoleccion; }
    public void setFechaRecoleccion(LocalDateTime fechaRecoleccion) { this.fechaRecoleccion = fechaRecoleccion; }
    public String getRegistradoPor() { return registradoPor; }
    public void setRegistradoPor(String registradoPor) { this.registradoPor = registradoPor; }
    public String getRegistradoPorNombre() { return registradoPorNombre; }
    public void setRegistradoPorNombre(String registradoPorNombre) { this.registradoPorNombre = registradoPorNombre; }
    public Instant getRegistradoEn() { return registradoEn; }
    public void setRegistradoEn(Instant registradoEn) { this.registradoEn = registradoEn; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public String getUbicacion() { return ubicacion; }
    public void setUbicacion(String ubicacion) { this.ubicacion = ubicacion; }
    public String getHashSha256() { return hashSha256; }
    public void setHashSha256(String hashSha256) { this.hashSha256 = hashSha256; }
}
