package cat.copernic.backendeasytraza.exceptions.proveidor;

public class ProveidorNoTrobatException extends RuntimeException {

    public ProveidorNoTrobatException(String message) {
        super(message);
    }

    public ProveidorNoTrobatException(String message, Throwable cause) {
        super(message, cause);
    }
}
