package co.edu.uts.forentrack.seguridad;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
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
 * HU-01 y HU-04. Las reglas de acceso viven en el servidor (REQ-FT-015):
 * ocultar una opcion del menu no basta (BR-FT-13).
 */
@Configuration
@EnableWebSecurity
public class SeguridadConfig {

    /** Roles que consultan casos y evidencias en el Sprint 1 (ACL-02: el Consultor no). */
    public static final String[] ROLES_CONSULTA = {
        "ADMINISTRADOR", "INVESTIGADOR", "FISCAL", "TECNICO_RECEPCION", "CUSTODIO",
        "SUPERVISOR_LABORATORIO", "PERITO", "ANALISTA_DIGITAL", "AUDITOR"
    };
    /** HU-05 y ACL-01. */
    public static final String[] ROLES_REGISTRAN_CASOS = {"ADMINISTRADOR", "INVESTIGADOR", "FISCAL"};
    /** HU-07. */
    public static final String[] ROLES_REGISTRAN_EVIDENCIAS = {"ADMINISTRADOR", "INVESTIGADOR", "TECNICO_RECEPCION"};

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Revisa la contrasena antes que el bloqueo y el estado de la cuenta. Asi, con una
     * contrasena equivocada siempre se ve el mismo mensaje y no se revela si la cuenta existe.
     */
    @Bean
    public DaoAuthenticationProvider authenticationProvider(UsuarioDetailsService detalles,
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
                .requestMatchers("/login", "/recuperar", "/restablecer", "/acceso-denegado", "/error").permitAll()
                .requestMatchers("/usuarios/**").hasRole("ADMINISTRADOR")
                .requestMatchers("/casos/nuevo").hasAnyRole(ROLES_REGISTRAN_CASOS)
                .requestMatchers("/casos/*/evidencias/nueva").hasAnyRole(ROLES_REGISTRAN_EVIDENCIAS)
                .requestMatchers("/casos/**", "/evidencias/**").hasAnyRole(ROLES_CONSULTA)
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
            // REQ-FT-012: permite cerrar las sesiones de una cuenta desactivada.
            .sessionManagement(sesion -> sesion
                .maximumSessions(-1)
                .sessionRegistry(sessionRegistry)
                .expiredUrl("/login?expirada"));
        return http.build();
    }
}
