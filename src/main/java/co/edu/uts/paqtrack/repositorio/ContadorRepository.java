package co.edu.uts.paqtrack.repositorio;

import co.edu.uts.paqtrack.modelo.Contador;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Consecutivos sin repetir, aunque dos usuarios registren al mismo tiempo (bloqueo de fila). */
public interface ContadorRepository extends JpaRepository<Contador, String> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Contador c where c.id = :id")
    Optional<Contador> bloquear(@Param("id") String id);

    /** Devuelve el siguiente valor del consecutivo. Se llama dentro de un metodo @Transactional. */
    default long siguiente(String clave) {
        Contador c = bloquear(clave).orElseGet(() -> saveAndFlush(new Contador(clave)));
        c.setValor(c.getValor() + 1);
        save(c);
        return c.getValor();
    }
}
