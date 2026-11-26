package co.edu.uts.paqtrack.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Consecutivos de los codigos de ordenes, paquetes y bodegas (por ejemplo "orden-2026" -> 7). */
@Entity
@Table(name = "contadores")
public class Contador {

    @Id
    @Column(length = 80)
    private String id;

    @Column(nullable = false)
    private long valor;

    protected Contador() {
    }

    public Contador(String id) {
        this.id = id;
    }

    public String getId() { return id; }
    public long getValor() { return valor; }
    public void setValor(long valor) { this.valor = valor; }
}
