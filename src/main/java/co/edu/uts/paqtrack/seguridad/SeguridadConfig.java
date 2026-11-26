package co.edu.uts.paqtrack.seguridad;

import co.edu.uts.paqtrack.modelo.Usuario;
import co.edu.uts.paqtrack.repositorio.UsuarioRepository;
import co.edu.uts.paqtrack.util.Correos;
import java.time.Instant;
import org.springframework.context.annotation.Bean;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.session.SessionRegistryImpl;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.session.HttpSessionEventPublisher;

/**
 * HU-04 y HU-12. Las reglas de acceso viven en el servidor (REQ-PT-015 y REQ-PT-052):
 * ocultar una opcion del menu no basta (BR-PT-13). Los controladores vuelven a revisar el rol.
 */
@Configuration
@EnableWebSecurity
public class SeguridadConfig {

    /** Roles que consultan ordenes, paquetes, bodegas e historial (ACL-02: el Consultor no). */
    public static final String[] ROLES_CONSULTA = {
        "ADMINISTRADOR", "ASESOR_SERVICIO", "JEFE_OPERACIONES", "RECEPCIONISTA", "OPERADOR_BODEGA",
        "COORDINADOR_RUTAS", "MENSAJERO", "AUDITOR"
    };
    /** HU-05 y ACL-01. */
    public static final String[] ROLES_REGISTRAN_ORDENES = {"ADMINISTRADOR", "ASESOR_SERVICIO", "JEFE_OPERACIONES"};
    /** HU-07. */
    public static final String[] ROLES_REGISTRAN_PAQUETES = {"ADMINISTRADOR", "ASESOR_SERVICIO", "RECEPCIONISTA"};
    /** HU-09 (BR-PT-26). */
    public static final String[] ROLES_CAMBIAN_ESTADO_ORDEN = {"ADMINISTRADOR", "JEFE_OPERACIONES"};
    /** HU-10 (BR-PT-30). */
    public static final String[] ROLES_GESTIONAN_BODEGAS = {"ADMINISTRADOR", "OPERADOR_BODEGA"};

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Revisa la contrasena antes que el bloqueo y el estado de la cuenta. Asi, con una
     * contrasena equivocada siempre se ve el mismo mensaje y no se revela si la cuenta existe.
     */
    /** Carga el usuario desde PostgreSQL para Spring Security. El correo es el nombre de usuario. */
    @Bean
    public UserDetailsService userDetailsService(UsuarioRepository usuarios) {
        return correo -> {
            Usuario u = usuarios.findByCorreo(Correos.normalizar(correo))
                    .orElseThrow(() -> new UsernameNotFoundException("Correo no registrado"));
            return User.withUsername(u.getCorreo())
                    .password(u.getContrasenaHash())
                    .roles(u.getRol().name())
                    .disabled(!u.isActivo())
                    .accountLocked(u.estaBloqueado(Instant.now()))
                    .build();
        };
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider(UserDetailsService detalles,
                                                            PasswordEncoder codificador) {
        DaoAuthenticationProvider proveedor = new DaoAuthenticationProvider();
        proveedor.setUserDetailsService(detalles);
        proveedor.setPasswordEncoder(codificador);
        proveedor.setPreAuthenticationChecks(usuario -> { });
        proveedor.setPostAuthenticationChecks(usuario -> {
            if (!usuario.isAccountNonLocked()) {
                throw new LockedException("Cuenta bloqueada");
            }
            if (!usuario.isEnabled()) {
                throw new DisabledException("Cuenta inactiva");
            }
        });
        return proveedor;
    }

    @Bean
    public SessionRegistry sessionRegistry() {
        return new SessionRegistryImpl();
    }

    @Bean
    public HttpSessionEventPublisher httpSessionEventPublisher() {
        return new HttpSessionEventPublisher();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http,
                                           ManejadorExitoLogin exito,
                                           ManejadorFalloLogin fallo,
                                           ManejadorAccesoDenegado accesoDenegado,
                                           SessionRegistry sessionRegistry) throws Exception {
        http
            .authorizeHttpRequests(acceso -> acceso
                // Pagina de aterrizaje publica (CR-002), inicio de sesion y recuperacion de contrasena
                .requestMatchers("/", "/login", "/recuperar", "/restablecer", "/acceso-denegado", "/error").permitAll()
                // REQ-PT-028, REQ-PT-040 y REQ-PT-058: la app solo usa GET y POST; nadie edita ni borra por API.
                .requestMatchers(HttpMethod.PUT).denyAll()
                .requestMatchers(HttpMethod.PATCH).denyAll()
                .requestMatchers(HttpMethod.DELETE).denyAll()
                .requestMatchers("/usuarios/**").hasRole("ADMINISTRADOR")
                .requestMatchers("/ordenes/nueva").hasAnyRole(ROLES_REGISTRAN_ORDENES)
                .requestMatchers("/ordenes/*/estado").hasAnyRole(ROLES_CAMBIAN_ESTADO_ORDEN)
                .requestMatchers("/ordenes/*/paquetes/nuevo").hasAnyRole(ROLES_REGISTRAN_PAQUETES)
                .requestMatchers("/bodegas/nueva", "/bodegas/*/desactivar", "/bodegas/*/activar")
                    .hasAnyRole(ROLES_GESTIONAN_BODEGAS)
                // BR-PT-41 y ACL-04: la entrega la registra solo el Mensajero; los demas movimientos, el Operador.
                .requestMatchers("/paquetes/*/movimientos/entrega").hasRole("MENSAJERO")
                .requestMatchers("/paquetes/*/movimientos/**").hasRole("OPERADOR_BODEGA")
                .requestMatchers("/ordenes/**", "/paquetes/**", "/bodegas/**").hasAnyRole(ROLES_CONSULTA)
                .anyRequest().authenticated())
            .formLogin(formulario -> formulario
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .usernameParameter("correo")
                .passwordParameter("contrasena")
                .successHandler(exito)
                .failureHandler(fallo)
                .permitAll())
            .logout(salida -> salida
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?salio")
                .permitAll())
            .exceptionHandling(errores -> errores.accessDeniedHandler(accesoDenegado))
            // REQ-PT-012: permite cerrar las sesiones de una cuenta desactivada.
            .sessionManagement(sesion -> sesion
                .maximumSessions(-1)
                .sessionRegistry(sessionRegistry)
                .expiredUrl("/login?expirada"));
        return http.build();
    }
}
