package cat.copernic.backendeasytraza.exceptions.usuari;

public class UsuariCreacioException extends RuntimeException {

    public UsuariCreacioException(String message) {
        super(message);
    }

    public UsuariCreacioException(String message, Throwable cause) {
        super(message, cause);
    }
}
