package cat.copernic.backendeasytraza.exceptions.producte;

public class ProducteNoTrobatException extends RuntimeException {

    public ProducteNoTrobatException(String message) {
        super(message);
    }

    public ProducteNoTrobatException(String message, Throwable cause) {
        super(message, cause);
    }
}