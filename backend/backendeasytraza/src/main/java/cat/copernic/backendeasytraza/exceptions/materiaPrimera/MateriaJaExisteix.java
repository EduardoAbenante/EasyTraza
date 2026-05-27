package cat.copernic.backendeasytraza.exceptions.materiaPrimera;

public class MateriaJaExisteix extends RuntimeException {
    
    public MateriaJaExisteix(String message) {
        super(message);
    }
    
    public MateriaJaExisteix(String message, Throwable cause) {
        super(message, cause);
    }
}
