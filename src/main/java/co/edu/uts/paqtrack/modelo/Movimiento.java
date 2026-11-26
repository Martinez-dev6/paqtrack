package co.edu.uts.paqtrack.modelo;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Un evento del historial del paquete (HU-12 y HU-13). Solo se insertan: nadie los edita ni los borra
 * (BR-PT-48, REQ-PT-058). La secuencia es unica por paquete y ordena el historial.
 */
@Document(collection = "movimientos")
@CompoundIndex(name = "secuencia_por_paquete", def = "{'paqueteCodigo': 1, 'secuencia': 1}", unique = true)
public class Movimiento {

    @Id
    private String id;
    private String paqueteCodigo;
    private String ordenCodigo;
    private int secuencia;
    private TipoMovimiento tipo;
    private EstadoPaquete estadoAnterior;
    private EstadoPaquete estadoNuevo;
    private String origen;
    private String destino;
    private String usuario;
    private String usuarioNombre;
    private Rol rol;
    /** Fecha-hora UTC puesta por el servidor (SUP-17). */
    private Instant fechaHora;
    private String observacion;
    /** Solo ENTREGA: nombre de quien recibio. */
    private String recibidoPor;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getPaqueteCodigo() { return paqueteCodigo; }
    public void setPaqueteCodigo(String paqueteCodigo) { this.paqueteCodigo = paqueteCodigo; }
    public String getOrdenCodigo() { return ordenCodigo; }
    public void setOrdenCodigo(String ordenCodigo) { this.ordenCodigo = ordenCodigo; }
    public int getSecuencia() { return secuencia; }
    public void setSecuencia(int secuencia) { this.secuencia = secuencia; }
    public TipoMovimiento getTipo() { return tipo; }
    public void setTipo(TipoMovimiento tipo) { this.tipo = tipo; }
    public EstadoPaquete getEstadoAnterior() { return estadoAnterior; }
    public void setEstadoAnterior(EstadoPaquete estadoAnterior) { this.estadoAnterior = estadoAnterior; }
    public EstadoPaquete getEstadoNuevo() { return estadoNuevo; }
    public void setEstadoNuevo(EstadoPaquete estadoNuevo) { this.estadoNuevo = estadoNuevo; }
    public String getOrigen() { return origen; }
    public void setOrigen(String origen) { this.origen = origen; }
    public String getDestino() { return destino; }
    public void setDestino(String destino) { this.destino = destino; }
    public String getUsuario() { return usuario; }
    public void setUsuario(String usuario) { this.usuario = usuario; }
    public String getUsuarioNombre() { return usuarioNombre; }
    public void setUsuarioNombre(String usuarioNombre) { this.usuarioNombre = usuarioNombre; }
    public Rol getRol() { return rol; }
    public void setRol(Rol rol) { this.rol = rol; }
    public Instant getFechaHora() { return fechaHora; }
    public void setFechaHora(Instant fechaHora) { this.fechaHora = fechaHora; }
    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }
    public String getRecibidoPor() { return recibidoPor; }
    public void setRecibidoPor(String recibidoPor) { this.recibidoPor = recibidoPor; }
}
