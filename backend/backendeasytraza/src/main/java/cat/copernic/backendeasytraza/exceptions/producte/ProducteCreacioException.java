package cat.copernic.backendeasytraza.exceptions.producte;

public class ProducteCreacioException extends RuntimeException {

    public ProducteCreacioException(String message) {
        super(message);
    }

    public ProducteCreacioException(String message, Throwable cause) {
        super(message, cause);
    }
}