package cat.copernic.backendeasytraza.exceptions.client;

public class ClientNoTrobatException extends RuntimeException {

    public ClientNoTrobatException(String message) {
        super(message);
    }

    public ClientNoTrobatException(String message, Throwable cause) {
        super(message, cause);
    }
}
