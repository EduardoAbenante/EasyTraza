package cat.copernic.backendeasytraza.exceptions.proveidor;

public class ProveidorJaExisteixException extends RuntimeException {
    
    public ProveidorJaExisteixException(String message) {
        super(message);
    }
    
    public ProveidorJaExisteixException(String message, Throwable cause) {
        super(message, cause);
    }
}
