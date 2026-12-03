package co.edu.uts.paqtrack.config;

import co.edu.uts.paqtrack.modelo.Bodega;
import co.edu.uts.paqtrack.modelo.Rol;
import co.edu.uts.paqtrack.modelo.TipoBodega;
import co.edu.uts.paqtrack.modelo.Usuario;
import co.edu.uts.paqtrack.repositorio.BodegaRepository;
import co.edu.uts.paqtrack.repositorio.UsuarioRepository;
import co.edu.uts.paqtrack.repositorio.ContadorRepository;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Crea un usuario ficticio por cada rol y dos bodegas de ejemplo la primera vez que arranca en el
 * entorno de pruebas (Ley 1581 de 2012: no se usan datos reales).
 */
@Component
@org.springframework.core.annotation.Order(1)
public class DatosIniciales implements CommandLineRunner {

    public static final String CONTRASENA_PRUEBAS = "Envio#2026";
    private static final Logger LOG = LoggerFactory.getLogger(DatosIniciales.class);

    private final UsuarioRepository usuarios;
    private final BodegaRepository bodegas;
    private final ContadorRepository contadores;
    private final PasswordEncoder codificador;
    private final boolean entornoPruebas;

    public DatosIniciales(UsuarioRepository usuarios, BodegaRepository bodegas, ContadorRepository contadores,
                          PasswordEncoder codificador,
                          @Value("${paqtrack.entorno-pruebas:true}") boolean entornoPruebas) {
        this.usuarios = usuarios;
        this.bodegas = bodegas;
        this.contadores = contadores;
        this.codificador = codificador;
        this.entornoPruebas = entornoPruebas;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (!entornoPruebas) {
            return;
        }
        if (usuarios.count() == 0) {
            crear("Ana Administradora", "admin@paqtrack.test", Rol.ADMINISTRADOR);
            crear("Sergio Asesor", "asesor1@paqtrack.test", Rol.ASESOR_SERVICIO);
            crear("Julia Jefe", "jefe1@paqtrack.test", Rol.JEFE_OPERACIONES);
            crear("Rosa Recepcionista", "recepcion1@paqtrack.test", Rol.RECEPCIONISTA);
            crear("Bernardo Bodega", "bodega1@paqtrack.test", Rol.OPERADOR_BODEGA);
            crear("Carmen Rutas", "rutas1@paqtrack.test", Rol.COORDINADOR_RUTAS);
            crear("Mateo Mensajero", "mensajero1@paqtrack.test", Rol.MENSAJERO);
            crear("Andrea Auditora", "auditor1@paqtrack.test", Rol.AUDITOR);
            crear("Carlos Consultor", "consultor1@paqtrack.test", Rol.CONSULTOR);
            LOG.info("Se crearon 9 usuarios de prueba (uno por rol) con la contraseña {}", CONTRASENA_PRUEBAS);
        }
        if (bodegas.count() == 0) {
            crearBodega("Bodega Central", "Bucaramanga", TipoBodega.BODEGA);
            crearBodega("Bodega Norte", "Cúcuta", TipoBodega.BODEGA);
            LOG.info("Se crearon 2 bodegas de ejemplo (BOD-001 y BOD-002)");
        }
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

    private void crearBodega(String nombre, String ciudad, TipoBodega tipo) {
        Bodega b = new Bodega();
        b.setCodigo(String.format("BOD-%03d", contadores.siguiente("bodegas")));
        b.setNombre(nombre);
        b.setCiudad(ciudad);
        b.setNombreNormalizado(Bodega.normalizar(nombre));
        b.setCiudadNormalizada(Bodega.normalizar(ciudad));
        b.setTipo(tipo);
        b.setActiva(true);
        b.setCreadoPor("sistema");
        b.setCreadoEn(Instant.now());
        bodegas.save(b);
    }
}
