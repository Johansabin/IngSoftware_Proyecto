package pe.edu.unsa.menteencasa.soportechat.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import pe.edu.unsa.menteencasa.soportechat.application.ChatSessionNotFoundException;

import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Traduce excepciones de dominio y aplicación de BC3 a códigos HTTP adecuados.
 */
@RestControllerAdvice(assignableTypes = SupportChatController.class)
public class SupportChatExceptionHandler {

    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class, NullPointerException.class})
    public ResponseEntity<Map<String, String>> handleBadRequest(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", ex.getMessage() != null ? ex.getMessage() : "Solicitud invalida"));
    }

    @ExceptionHandler({ChatSessionNotFoundException.class, NoSuchElementException.class})
    public ResponseEntity<Map<String, String>> handleNotFound(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", ex.getMessage() != null ? ex.getMessage() : "Sesion de chat no encontrada"));
    }
}
