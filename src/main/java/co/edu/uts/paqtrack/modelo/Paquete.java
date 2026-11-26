package co.edu.uts.paqtrack.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;

/** Paquete de una orden (HU-07). Su estado y ubicacion cambian con los movimientos (HU-11 y HU-12). */
@Entity
@Table(name = "paquetes")
public class Paquete {

    public static final String UBICACION_INICIAL = "Mostrador";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** REQ-PT-053: control de concurrencia optimista; cambia con cada movimiento. */
    @Version
    private Long version;

    /** Formato {codigo de la orden}-PQ-NNN (SUP-06). */
    @Column(nullable = false, unique = true, length = 30)
    private String codigo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "orden_id", nullable = false)
    private Orden orden;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TipoPaquete tipo;

    @Column(nullable = false, length = 300)
    private String descripcion;

    @Column(name = "peso_kg", nullable = false, precision = 4, scale = 2)
    private BigDecimal pesoKg;

    @Column(name = "valor_declarado", nullable = false)
    private Long valorDeclarado;

    @Column(name = "fecha_recepcion", nullable = false)
    private LocalDateTime fechaRecepcion;

    @Column(name = "registrado_por", nullable = false, length = 150)
    private String registradoPor;

    @Column(name = "registrado_por_nombre", nullable = false, length = 100)
    private String registradoPorNombre;

    @Column(name = "registrado_en", nullable = false)
    private Instant registradoEn;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoPaquete estado = EstadoPaquete.REGISTRADO;

    /** Bodega donde esta (EN_BODEGA) o de donde salio (EN_TRASLADO, EN_RUTA). */
    @Column(name = "bodega_codigo", length = 10)
    private String bodegaCodigo;

    /** Ubicacion dentro de la bodega, por ejemplo "Estante A-03". */
    @Column(name = "ubicacion_interna", length = 40)
    private String ubicacionInterna;

    /** Solo EN_TRASLADO: bodega hacia la que va. */
    @Column(name = "bodega_destino_codigo", length = 10)
    private String bodegaDestinoCodigo;

    /** Texto que se muestra como "Ubicacion actual". */
    @Column(nullable = false, length = 200)
    private String ubicacion = UBICACION_INICIAL;

    /** Nombre de quien recibio la entrega (HU-12). */
    @Column(name = "recibido_por", length = 100)
    private String recibidoPor;

    /** Se llena en el Sprint 3; mientras tanto se muestra "Pendiente" (REQ-PT-026). */
    @Column(name = "prueba_entrega", length = 300)
    private String pruebaEntrega;

    public boolean isFragil() {
        return tipo == TipoPaquete.FRAGIL;
    }

    /** Codigo de la orden, para las vistas y el historial. */
    public String getOrdenCodigo() {
        return orden == null ? null : orden.getCodigo();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public Orden getOrden() { return orden; }
    public void setOrden(Orden orden) { this.orden = orden; }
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
