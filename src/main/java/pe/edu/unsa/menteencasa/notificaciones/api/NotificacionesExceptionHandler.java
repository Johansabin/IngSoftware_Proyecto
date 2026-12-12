package pe.edu.unsa.menteencasa.notificaciones.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import pe.edu.unsa.menteencasa.notificaciones.application.RecordatorioNotFoundException;

import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Traduce excepciones de dominio/aplicación de BC5 a códigos HTTP adecuados.
 */
@RestControllerAdvice(assignableTypes = RecordatorioController.class)
public class NotificacionesExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleBadRequest(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", ex.getMessage() != null ? ex.getMessage() : "Solicitud invalida"));
    }

    @ExceptionHandler({RecordatorioNotFoundException.class, NoSuchElementException.class})
    public ResponseEntity<Map<String, String>> handleNotFound(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", ex.getMessage() != null ? ex.getMessage() : "Recordatorio no encontrado"));
    }
}
