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
import jakarta.persistence.PreRemove;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;
import org.hibernate.annotations.Immutable;

/**
 * Un evento del historial del paquete (HU-12 y HU-13). Solo se insertan: la entidad es inmutable
 * y cualquier intento de editarla o borrarla se rechaza (BR-PT-48, REQ-PT-058).
 * La secuencia es unica por paquete y ordena el historial.
 */
@Entity
@Immutable
@Table(name = "movimientos", uniqueConstraints = @UniqueConstraint(name = "uk_movimiento_secuencia",
        columnNames = {"paquete_id", "secuencia"}))
public class Movimiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "paquete_id", nullable = false)
    private Paquete paquete;

    @Column(nullable = false)
    private int secuencia;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoMovimiento tipo;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_anterior", length = 20)
    private EstadoPaquete estadoAnterior;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_nuevo", nullable = false, length = 20)
    private EstadoPaquete estadoNuevo;

    @Column(length = 120)
    private String origen;

    @Column(nullable = false, length = 120)
    private String destino;

    @Column(nullable = false, length = 150)
    private String usuario;

    @Column(name = "usuario_nombre", nullable = false, length = 100)
    private String usuarioNombre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Rol rol;

    /** Fecha-hora UTC puesta por el servidor (SUP-17). */
    @Column(name = "fecha_hora", nullable = false)
    private Instant fechaHora;

    @Column(length = 300)
    private String observacion;

    /** Solo ENTREGA: nombre de quien recibio. */
    @Column(name = "recibido_por", length = 100)
    private String recibidoPor;

    @PreUpdate
    @PreRemove
    void impedirCambios() {
        throw new IllegalStateException("El historial no se puede editar ni borrar");
    }

    public String getPaqueteCodigo() {
        return paquete == null ? null : paquete.getCodigo();
    }

    public Long getId() { return id; }
    public Paquete getPaquete() { return paquete; }
    public void setPaquete(Paquete paquete) { this.paquete = paquete; }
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
