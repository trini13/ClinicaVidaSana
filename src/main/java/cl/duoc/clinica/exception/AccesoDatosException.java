package cl.duoc.clinica.exception;

/**
 * Excepción propia: se lanza cuando algo falla al hablar con la base de datos.
 * Es "unchecked" (RuntimeException) para no llenar el código de try/catch;
 * el controlador la atrapa y muestra el mensaje en pantalla.
 */
public class AccesoDatosException extends RuntimeException {

    public AccesoDatosException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }

    public AccesoDatosException(String mensaje) {
        super(mensaje);
    }
}
