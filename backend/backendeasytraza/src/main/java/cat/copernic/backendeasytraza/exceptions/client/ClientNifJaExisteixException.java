package cat.copernic.backendeasytraza.exceptions.client;

public class ClientNifJaExisteixException extends RuntimeException {

    public ClientNifJaExisteixException(String message) {
        super(message);
    }

    public ClientNifJaExisteixException(String message, Throwable cause) {
        super(message, cause);
    }
}
