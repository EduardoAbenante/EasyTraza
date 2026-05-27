package cat.copernic.backendeasytraza.exceptions.materiaPrimera;

public class MateriaPrimeraNoTrobadaException extends RuntimeException {

    public MateriaPrimeraNoTrobadaException(String message) {
        super(message);
    }

    public MateriaPrimeraNoTrobadaException(String message, Throwable cause) {
        super(message, cause);
    }
}