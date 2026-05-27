package cat.copernic.backendeasytraza.exceptions.client;

public class ClientCreacioException extends RuntimeException {

    public ClientCreacioException(String message) {
        super(message);
    }

    public ClientCreacioException(String message, Throwable cause) {
        super(message, cause);
    }
}