package co.edu.uts.paqtrack.modelo;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/** Paquete de una orden (HU-07). Su estado y ubicacion cambian con los movimientos (HU-11 y HU-12). */
@Document(collection = "paquetes")
public class Paquete {

    public static final String UBICACION_INICIAL = "Mostrador";

    @Id
    private String id;
    /** REQ-PT-053: control de concurrencia optimista; cambia con cada movimiento. */
    @Version
    private Long version;
    /** Formato {codigo de la orden}-PQ-NNN (SUP-06). */
    @Indexed(unique = true)
    private String codigo;
    @Indexed
    private String ordenCodigo;
    private TipoPaquete tipo;
    private String descripcion;
    private BigDecimal pesoKg;
    private Long valorDeclarado;
    private LocalDateTime fechaRecepcion;
    private String registradoPor;
    private String registradoPorNombre;
    private Instant registradoEn;
    private EstadoPaquete estado = EstadoPaquete.REGISTRADO;
    /** Bodega donde esta (EN_BODEGA) o de donde salio (EN_TRASLADO, EN_RUTA). */
    @Indexed
    private String bodegaCodigo;
    /** Ubicacion dentro de la bodega, por ejemplo "Estante A-03". */
    private String ubicacionInterna;
    /** Solo EN_TRASLADO: bodega hacia la que va. */
    @Indexed
    private String bodegaDestinoCodigo;
    /** Texto que se muestra como "Ubicacion actual". */
    private String ubicacion = UBICACION_INICIAL;
    /** Nombre de quien recibio la entrega (HU-12). */
    private String recibidoPor;
    /** Se llena en el Sprint 3; mientras tanto se muestra "Pendiente" (REQ-PT-026). */
    private String pruebaEntrega;

    public boolean isFragil() {
        return tipo == TipoPaquete.FRAGIL;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getOrdenCodigo() { return ordenCodigo; }
    public void setOrdenCodigo(String ordenCodigo) { this.ordenCodigo = ordenCodigo; }
    public TipoPaquete getTipo() { return tipo; }
    public void setTipo(TipoPaquete tipo) { this.tipo = tipo; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public BigDecimal getPesoKg() { return pesoKg; }
    public void setPesoKg(BigDecimal pesoKg) { this.pesoKg = pesoKg; }
    public Long getValorDeclarado() { return valorDeclarado; }
    public void setValorDeclarado(Long valorDeclarado) { this.valorDeclarado = valorDeclarado; }
    public LocalDateTime getFechaRecepcion() { return fechaRecepcion; }
    public void setFechaRecepcion(LocalDateTime fechaRecepcion) { this.fechaRecepcion = fechaRecepcion; }
    public String getRegistradoPor() { return registradoPor; }
    public void setRegistradoPor(String registradoPor) { this.registradoPor = registradoPor; }
    public String getRegistradoPorNombre() { return registradoPorNombre; }
    public void setRegistradoPorNombre(String registradoPorNombre) { this.registradoPorNombre = registradoPorNombre; }
    public Instant getRegistradoEn() { return registradoEn; }
    public void setRegistradoEn(Instant registradoEn) { this.registradoEn = registradoEn; }
    public EstadoPaquete getEstado() { return estado; }
    public void setEstado(EstadoPaquete estado) { this.estado = estado; }
    public String getBodegaCodigo() { return bodegaCodigo; }
    public void setBodegaCodigo(String bodegaCodigo) { this.bodegaCodigo = bodegaCodigo; }
    public String getUbicacionInterna() { return ubicacionInterna; }
    public void setUbicacionInterna(String ubicacionInterna) { this.ubicacionInterna = ubicacionInterna; }
    public String getBodegaDestinoCodigo() { return bodegaDestinoCodigo; }
    public void setBodegaDestinoCodigo(String bodegaDestinoCodigo) { this.bodegaDestinoCodigo = bodegaDestinoCodigo; }
    public String getUbicacion() { return ubicacion; }
    public void setUbicacion(String ubicacion) { this.ubicacion = ubicacion; }
    public String getRecibidoPor() { return recibidoPor; }
    public void setRecibidoPor(String recibidoPor) { this.recibidoPor = recibidoPor; }
    public String getPruebaEntrega() { return pruebaEntrega; }
    public void setPruebaEntrega(String pruebaEntrega) { this.pruebaEntrega = pruebaEntrega; }
}
