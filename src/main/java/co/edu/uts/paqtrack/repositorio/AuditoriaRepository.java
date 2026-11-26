package co.edu.uts.paqtrack.repositorio;

import co.edu.uts.paqtrack.modelo.RegistroAuditoria;
import co.edu.uts.paqtrack.util.Sesion;
import java.time.Instant;
import org.springframework.data.jpa.repository.JpaRepository;

/** REQ-PT-027: usuario, rol, accion, objeto, resultado y fecha-hora UTC. Solo se insertan registros. */
public interface AuditoriaRepository extends JpaRepository<RegistroAuditoria, Long> {

    default void registrar(String usuario, String rol, String accion, String objeto, String resultado) {
        RegistroAuditoria r = new RegistroAuditoria();
        r.setUsuario(usuario == null || usuario.isBlank() ? "(sin correo)" : usuario);
        r.setRol(rol == null ? "-" : rol);
        r.setAccion(accion);
        r.setObjeto(objeto);
        r.setResultado(resultado);
        r.setFechaHora(Instant.now());
        save(r);
    }

    /** Registra la accion a nombre del usuario que tiene la sesion iniciada. */
    default void registrarActual(String accion, String objeto, String resultado) {
        registrar(Sesion.correo().orElse("(anónimo)"), Sesion.rol().map(Enum::name).orElse("-"),
                accion, objeto, resultado);
    }
}
