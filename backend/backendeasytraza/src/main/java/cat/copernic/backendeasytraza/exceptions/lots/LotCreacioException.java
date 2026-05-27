package cat.copernic.backendeasytraza.exceptions.lots;

public class LotCreacioException extends RuntimeException {

    public LotCreacioException(String message) {
        super(message);
    }

    public LotCreacioException(String message, Throwable cause) {
        super(message, cause);
    }
}
