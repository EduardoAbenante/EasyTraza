package cat.copernic.backendeasytraza.exceptions.usuari;

public class UsuariNoTrobatException extends RuntimeException {

    public UsuariNoTrobatException(String message) {
        super(message);
    }

    public UsuariNoTrobatException(String message, Throwable cause) {
        super(message, cause);
    }
}