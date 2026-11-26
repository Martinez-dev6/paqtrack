package co.edu.uts.paqtrack.modelo;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/** Orden de envio (HU-05). Su estado cambia en HU-09. */
@Document(collection = "ordenes")
public class Orden {

    @Id
    private String id;
    /** Formato ORD-AAAA-NNNN (SUP-05). */
    @Indexed(unique = true)
    private String codigo;
    private String remitenteNombre;
    private String remitenteTelefono;
    private String destinatarioNombre;
    private String destinatarioDireccion;
    private String destinatarioCiudad;
    private String destinatarioTelefono;
    private String observaciones;
    private EstadoOrden estado = EstadoOrden.ABIERTA;
    private String creadoPor;
    private String creadoPorNombre;
    private Instant creadoEn;
    /** REQ-PT-030: quien hizo el ultimo cambio de estado y cuando (UTC). */
    private String estadoCambiadoPor;
    private String estadoCambiadoPorNombre;
    private Instant estadoCambiadoEn;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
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
}
