package cat.copernic.backendeasytraza.exceptions.lots;

public class LotProveidorNoTrobatException extends RuntimeException {

    public LotProveidorNoTrobatException(String message) {
        super(message);
    }

    public LotProveidorNoTrobatException(String message, Throwable cause) {
        super(message, cause);
    }
}
