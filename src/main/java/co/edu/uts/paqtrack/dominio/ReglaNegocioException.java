package co.edu.uts.paqtrack.dominio;

/** Una regla de negocio impide la accion; el mensaje se muestra al usuario. */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
