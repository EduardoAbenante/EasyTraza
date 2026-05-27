package cat.copernic.backendeasytraza.exceptions;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.CannotCreateTransactionException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.sql.SQLNonTransientConnectionException;
import java.util.HashMap;
import java.util.Map;

import com.mysql.cj.jdbc.exceptions.CommunicationsException;

import cat.copernic.backendeasytraza.exceptions.groq.GroqServiceException;
import cat.copernic.backendeasytraza.exceptions.ocr.OcrProcessException;
import cat.copernic.backendeasytraza.exceptions.usuari.UsuariJaExisteixException;

import org.hibernate.HibernateException;
import org.hibernate.exception.JDBCConnectionException;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(org.springframework.security.access.AccessDeniedException.class)
    public Object handleAccessDenied(Exception ex, Model model, HttpServletRequest request) {

        logger.warn("Accés denegat: {}", ex.getMessage());

        String message = "error.forbidden.access";

        if (isApiRequest(request)) {
            return jsonError(message, HttpStatus.FORBIDDEN);
        }

        return htmlError(message, model);
    }

    @ExceptionHandler({
            UsuariJaExisteixException.class,
    })
    public Object handleBusinessErrors(Exception ex, Model model, HttpServletRequest request) {

        logger.warn("⚠️ Error de negoci: {}", ex.getMessage());

        String message = ex.getMessage(); // ya es una key o mensaje dinámico

        if (isApiRequest(request)) {
            return jsonError(message, HttpStatus.BAD_REQUEST);
        }

        return htmlError(message, model);
    }

    @ExceptionHandler({
            OcrProcessException.class,
            GroqServiceException.class
    })
    public Object handleOcrGroq(Exception ex, Model model, HttpServletRequest request) {

        logger.error("Error OCR/Groq: {}", ex.getMessage());

        String message = "error.ocr.processing";

        if (isApiRequest(request)) {
            return jsonError(message, HttpStatus.INTERNAL_SERVER_ERROR);
        }

        return htmlError(message, model);
    }

    @ExceptionHandler({
            CannotCreateTransactionException.class,
            JDBCConnectionException.class,
            SQLNonTransientConnectionException.class,
            CommunicationsException.class,
            DataAccessResourceFailureException.class,
            HibernateException.class
    })
    public Object handleDatabaseDown(Exception ex, Model model, HttpServletRequest request) {

        logger.error("Error de connexió amb la base de dades: {}", ex.getMessage());

        String message = "error.database.unavailable";

        if (isApiRequest(request)) {
            return jsonError(message, HttpStatus.SERVICE_UNAVAILABLE);
        }

        return htmlError(message, model);
    }

    @ExceptionHandler(Exception.class)
    public Object handleGeneral(Exception ex, Model model, HttpServletRequest request) {

        logger.error("Error inesperat: ", ex);

        String message = "error.unexpected";

        if (isApiRequest(request)) {
            return jsonError(message, HttpStatus.INTERNAL_SERVER_ERROR);
        }

        return htmlError(message, model);
    }

    private boolean isApiRequest(HttpServletRequest request) {
        String accept = request.getHeader("Accept");
        return accept != null && accept.contains("application/json");
    }

    private ResponseEntity<Map<String, String>> jsonError(String msg, HttpStatus status) {
        Map<String, String> body = new HashMap<>();
        body.put("error", msg);
        return new ResponseEntity<>(body, status);
    }

    private String htmlError(String msg, Model model) {
        model.addAttribute("errorMessage", msg);
        return "error/general";
    }
}
