package cat.copernic.backendeasytraza.exceptions.usuari;

public class UsuariFotoException extends RuntimeException {

    public UsuariFotoException(String message) {
        super(message);
    }

    public UsuariFotoException(String message, Throwable cause) {
        super(message, cause);
    }
}
