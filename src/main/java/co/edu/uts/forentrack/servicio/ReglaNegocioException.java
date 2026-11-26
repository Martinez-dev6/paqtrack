package co.edu.uts.forentrack.servicio;

/** Una regla de negocio impide la accion; el mensaje se muestra al usuario. */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
