package pe.edu.unsa.menteencasa.notificaciones.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import pe.edu.unsa.menteencasa.comun.AccesoDenegadoException;
import pe.edu.unsa.menteencasa.notificaciones.application.EstudianteNoEncontradoException;
import pe.edu.unsa.menteencasa.notificaciones.application.RecordatorioNotFoundException;

import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Traduce excepciones de dominio/aplicación de BC5 a códigos HTTP adecuados.
 */
@RestControllerAdvice(assignableTypes = RecordatorioController.class)
public class NotificacionesExceptionHandler {

    private static final String KEY_ERROR = "error";

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleBadRequest(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of(KEY_ERROR, ex.getMessage() != null ? ex.getMessage() : "Solicitud invalida"));
    }

    @ExceptionHandler(AccesoDenegadoException.class)
    public ResponseEntity<Map<String, String>> handleForbidden(AccesoDenegadoException ex) {
        String mensaje = ex.getMessage() != null ? ex.getMessage() : "Acceso denegado";
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of(
                        "codigo", "ACCESO_DENEGADO",
                        KEY_ERROR, mensaje,
                        "mensaje", mensaje));
    }

    @ExceptionHandler({
            RecordatorioNotFoundException.class,
            EstudianteNoEncontradoException.class,
            NoSuchElementException.class
    })
    public ResponseEntity<Map<String, String>> handleNotFound(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of(KEY_ERROR, ex.getMessage() != null ? ex.getMessage() : "Recurso no encontrado"));
    }
}
