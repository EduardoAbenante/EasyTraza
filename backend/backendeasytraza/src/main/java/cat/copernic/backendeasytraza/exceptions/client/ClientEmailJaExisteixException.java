package cat.copernic.backendeasytraza.exceptions.client;

public class ClientEmailJaExisteixException extends RuntimeException {

    public ClientEmailJaExisteixException(String message) {
        super(message);
    }

    public ClientEmailJaExisteixException(String message, Throwable cause) {
        super(message, cause);
    }
}