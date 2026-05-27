package cat.copernic.backendeasytraza.exceptions.albara;

public class AlbaraJaExisteixException extends RuntimeException {

    public AlbaraJaExisteixException(String message) {
        super(message);
    }

    public AlbaraJaExisteixException(String message, Throwable cause) {
        super(message, cause);
    }
}
