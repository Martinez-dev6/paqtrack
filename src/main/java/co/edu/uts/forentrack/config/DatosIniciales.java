package co.edu.uts.forentrack.config;

import co.edu.uts.forentrack.modelo.Rol;
import co.edu.uts.forentrack.modelo.Usuario;
import co.edu.uts.forentrack.repositorio.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Crea un usuario ficticio por cada rol la primera vez que arranca en el entorno de pruebas
 * (Ley 1581 de 2012: no se usan datos reales).
 */
@Component
public class DatosIniciales implements CommandLineRunner {

    public static final String CONTRASENA_PRUEBAS = "Forense#2026";
    private static final Logger LOG = LoggerFactory.getLogger(DatosIniciales.class);

    private final UsuarioRepository usuarios;
    private final PasswordEncoder codificador;
    private final boolean entornoPruebas;

    public DatosIniciales(UsuarioRepository usuarios, PasswordEncoder codificador,
                          @Value("${forentrack.entorno-pruebas:true}") boolean entornoPruebas) {
        this.usuarios = usuarios;
        this.codificador = codificador;
        this.entornoPruebas = entornoPruebas;
    }

    @Override
    public void run(String... args) {
        if (!entornoPruebas || usuarios.count() > 0) {
            return;
        }
        crear("Ana Administradora", "admin@forentrack.test", Rol.ADMINISTRADOR);
        crear("Iván Investigador", "investigador1@forentrack.test", Rol.INVESTIGADOR);
        crear("Fabiola Fiscal", "fiscal1@forentrack.test", Rol.FISCAL);
        crear("Tomás Técnico", "tecnico1@forentrack.test", Rol.TECNICO_RECEPCION);
        crear("Carla Custodia", "custodio1@forentrack.test", Rol.CUSTODIO);
        crear("Samuel Supervisor", "supervisor1@forentrack.test", Rol.SUPERVISOR_LABORATORIO);
        crear("Paula Perito", "perito1@forentrack.test", Rol.PERITO);
        crear("Diego Analista", "analista1@forentrack.test", Rol.ANALISTA_DIGITAL);
        crear("Andrea Auditora", "auditor1@forentrack.test", Rol.AUDITOR);
        crear("Carlos Consultor", "consultor1@forentrack.test", Rol.CONSULTOR);
        LOG.info("Se crearon 10 usuarios de prueba (uno por rol) con la contraseña {}", CONTRASENA_PRUEBAS);
    }

    private void crear(String nombre, String correo, Rol rol) {
        Usuario u = new Usuario();
        u.setNombre(nombre);
        u.setCorreo(correo);
        u.setRol(rol);
        u.setActivo(true);
        u.setContrasenaHash(codificador.encode(CONTRASENA_PRUEBAS));
        usuarios.save(u);
    }
}
