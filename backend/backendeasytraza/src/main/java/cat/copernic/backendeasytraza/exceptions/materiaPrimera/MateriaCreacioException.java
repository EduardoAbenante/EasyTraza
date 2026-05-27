package cat.copernic.backendeasytraza.exceptions.materiaPrimera;

public class MateriaCreacioException extends RuntimeException {

    public MateriaCreacioException(String message) {
        super(message);
    }

    public MateriaCreacioException(String message, Throwable cause) {
        super(message, cause);
    }
}
