package cat.copernic.backendeasytraza.exceptions.lots;

public class LotJaExisteixException extends RuntimeException {
    
    public LotJaExisteixException(String message) {
        super(message);
    }
    
    public LotJaExisteixException(String message, Throwable cause) {
        super(message, cause);
    }
}
