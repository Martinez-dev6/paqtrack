package co.edu.uts.paqtrack.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/** Orden de envio (HU-05). Su estado cambia en HU-09. Una orden tiene muchos paquetes. */
@Entity
@Table(name = "ordenes")
public class Orden {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Formato ORD-AAAA-NNNN (SUP-05). */
    @Column(nullable = false, unique = true, length = 20)
    private String codigo;

    @Column(name = "remitente_nombre", nullable = false, length = 100)
    private String remitenteNombre;

    @Column(name = "remitente_telefono", nullable = false, length = 10)
    private String remitenteTelefono;

    @Column(name = "destinatario_nombre", nullable = false, length = 100)
    private String destinatarioNombre;

    @Column(name = "destinatario_direccion", nullable = false, length = 150)
    private String destinatarioDireccion;

    @Column(name = "destinatario_ciudad", nullable = false, length = 60)
    private String destinatarioCiudad;

    @Column(name = "destinatario_telefono", nullable = false, length = 10)
    private String destinatarioTelefono;

    @Column(length = 500)
    private String observaciones;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoOrden estado = EstadoOrden.ABIERTA;

    @Column(name = "creado_por", nullable = false, length = 150)
    private String creadoPor;

    @Column(name = "creado_por_nombre", nullable = false, length = 100)
    private String creadoPorNombre;

    @Column(name = "creado_en", nullable = false)
    private Instant creadoEn;

    /** REQ-PT-030: quien hizo el ultimo cambio de estado y cuando (UTC). */
    @Column(name = "estado_cambiado_por", length = 150)
    private String estadoCambiadoPor;

    @Column(name = "estado_cambiado_por_nombre", length = 100)
    private String estadoCambiadoPorNombre;

    @Column(name = "estado_cambiado_en")
    private Instant estadoCambiadoEn;

    @OneToMany(mappedBy = "orden")
    @OrderBy("codigo ASC")
    private List<Paquete> paquetes = new ArrayList<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getRemitenteNombre() { return remitenteNombre; }
    public void setRemitenteNombre(String remitenteNombre) { this.remitenteNombre = remitenteNombre; }
    public String getRemitenteTelefono() { return remitenteTelefono; }
    public void setRemitenteTelefono(String remitenteTelefono) { this.remitenteTelefono = remitenteTelefono; }
    public String getDestinatarioNombre() { return destinatarioNombre; }
    public void setDestinatarioNombre(String destinatarioNombre) { this.destinatarioNombre = destinatarioNombre; }
    public String getDestinatarioDireccion() { return destinatarioDireccion; }
    public void setDestinatarioDireccion(String destinatarioDireccion) { this.destinatarioDireccion = destinatarioDireccion; }
    public String getDestinatarioCiudad() { return destinatarioCiudad; }
    public void setDestinatarioCiudad(String destinatarioCiudad) { this.destinatarioCiudad = destinatarioCiudad; }
    public String getDestinatarioTelefono() { return destinatarioTelefono; }
    public void setDestinatarioTelefono(String destinatarioTelefono) { this.destinatarioTelefono = destinatarioTelefono; }
    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }
    public EstadoOrden getEstado() { return estado; }
    public void setEstado(EstadoOrden estado) { this.estado = estado; }
    public String getCreadoPor() { return creadoPor; }
    public void setCreadoPor(String creadoPor) { this.creadoPor = creadoPor; }
    public String getCreadoPorNombre() { return creadoPorNombre; }
    public void setCreadoPorNombre(String creadoPorNombre) { this.creadoPorNombre = creadoPorNombre; }
    public Instant getCreadoEn() { return creadoEn; }
    public void setCreadoEn(Instant creadoEn) { this.creadoEn = creadoEn; }
    public String getEstadoCambiadoPor() { return estadoCambiadoPor; }
    public void setEstadoCambiadoPor(String estadoCambiadoPor) { this.estadoCambiadoPor = estadoCambiadoPor; }
    public String getEstadoCambiadoPorNombre() { return estadoCambiadoPorNombre; }
    public void setEstadoCambiadoPorNombre(String estadoCambiadoPorNombre) { this.estadoCambiadoPorNombre = estadoCambiadoPorNombre; }
    public Instant getEstadoCambiadoEn() { return estadoCambiadoEn; }
    public void setEstadoCambiadoEn(Instant estadoCambiadoEn) { this.estadoCambiadoEn = estadoCambiadoEn; }
    public List<Paquete> getPaquetes() { return paquetes; }
}
