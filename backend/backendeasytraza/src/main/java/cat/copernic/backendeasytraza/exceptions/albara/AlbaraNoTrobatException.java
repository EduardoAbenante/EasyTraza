package cat.copernic.backendeasytraza.exceptions.albara;

public class AlbaraNoTrobatException extends RuntimeException {

    public AlbaraNoTrobatException(String message) {
        super(message);
    }

    public AlbaraNoTrobatException(String message, Throwable cause) {
        super(message, cause);
    }
}