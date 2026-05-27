package cat.copernic.backendeasytraza.exceptions.ocr;

public class OcrProcessException extends RuntimeException {

    public OcrProcessException(String message) {
        super(message);
    }

    public OcrProcessException(String message, Throwable cause) {
        super(message, cause);
    }
}
