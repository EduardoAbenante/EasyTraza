package cat.copernic.backendeasytraza.exceptions.usuari;

public class UsuariNoIdentificatException extends RuntimeException {

    public UsuariNoIdentificatException(String message) {
        super(message);
    }

    public UsuariNoIdentificatException(String message, Throwable cause) {
        super(message, cause);
    }
}