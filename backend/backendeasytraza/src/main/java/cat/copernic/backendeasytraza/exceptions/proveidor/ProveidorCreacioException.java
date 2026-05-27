package cat.copernic.backendeasytraza.exceptions.proveidor;

public class ProveidorCreacioException extends RuntimeException {

    public ProveidorCreacioException(String message) {
        super(message);
    }

    public ProveidorCreacioException(String message, Throwable cause) {
        super(message, cause);
    }
}