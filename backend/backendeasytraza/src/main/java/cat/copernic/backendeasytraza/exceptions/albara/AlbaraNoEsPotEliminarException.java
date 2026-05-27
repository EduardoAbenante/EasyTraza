package cat.copernic.backendeasytraza.exceptions.albara;

public class AlbaraNoEsPotEliminarException extends RuntimeException {

    public AlbaraNoEsPotEliminarException(String message) {
        super(message);
    }

    public AlbaraNoEsPotEliminarException(String message, Throwable cause) {
        super(message, cause);
    }
}