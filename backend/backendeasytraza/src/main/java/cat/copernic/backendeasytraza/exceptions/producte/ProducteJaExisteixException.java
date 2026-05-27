package cat.copernic.backendeasytraza.exceptions.producte;

public class ProducteJaExisteixException extends RuntimeException {
    
    public ProducteJaExisteixException(String message) {
        super(message);
    }
    
    public ProducteJaExisteixException(String message, Throwable cause) {
        super(message, cause);
    }
}
