package co.edu.uts.forentrack.servicio;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** AC-009.1: politica de contrasenas (SUP-04). */
class PoliticaContrasenaTest {

    @Test
    void aceptaUnaContrasenaQueCumpleTodo() {
        assertThat(PoliticaContrasena.validar("Forense#2026")).isEmpty();
    }

    @Test
    void rechazaSinMayusculaNiSimbolo() {
        assertThat(PoliticaContrasena.validar("forense2026"))
                .containsExactlyInAnyOrder("Falta una letra mayúscula", "Falta un símbolo (por ejemplo # $ % &)");
    }

    @Test
    void rechazaConMenosDeOchoCaracteres() {
        assertThat(PoliticaContrasena.validar("Fo#1")).contains("Debe tener al menos 8 caracteres");
    }

    @Test
    void rechazaContrasenaVacia() {
        assertThat(PoliticaContrasena.validar(null)).hasSize(5);
    }
}
