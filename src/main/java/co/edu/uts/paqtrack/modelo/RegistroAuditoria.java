package co.edu.uts.paqtrack.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PreRemove;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.Instant;
import org.hibernate.annotations.Immutable;

/**
 * REQ-PT-027. Solo se insertan registros: la entidad es inmutable y cualquier intento de
 * modificarla o borrarla desde la aplicacion se rechaza (REQ-PT-028).
 */
@Entity
@Immutable
@Table(name = "auditoria")
public class RegistroAuditoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String usuario;

    @Column(nullable = false, length = 30)
    private String rol;

    @Column(nullable = false, length = 100)
    private String accion;

    @Column(length = 300)
    private String objeto;

    @Column(nullable = false, length = 300)
    private String resultado;

    /** Se guarda en UTC. */
    @Column(name = "fecha_hora", nullable = false)
    private Instant fechaHora;

    @PreUpdate
    @PreRemove
    void impedirCambios() {
        throw new IllegalStateException("La auditoría no se puede editar ni borrar");
    }

    public Long getId() { return id; }
    public String getUsuario() { return usuario; }
    public void setUsuario(String usuario) { this.usuario = usuario; }
    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }
    public String getAccion() { return accion; }
    public void setAccion(String accion) { this.accion = accion; }
    public String getObjeto() { return objeto; }
    public void setObjeto(String objeto) { this.objeto = objeto; }
    public String getResultado() { return resultado; }
    public void setResultado(String resultado) { this.resultado = resultado; }
    public Instant getFechaHora() { return fechaHora; }
    public void setFechaHora(Instant fechaHora) { this.fechaHora = fechaHora; }
}
