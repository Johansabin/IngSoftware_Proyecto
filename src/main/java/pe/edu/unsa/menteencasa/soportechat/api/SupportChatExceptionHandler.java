package pe.edu.unsa.menteencasa.soportechat.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import pe.edu.unsa.menteencasa.comun.AccesoDenegadoException;
import pe.edu.unsa.menteencasa.soportechat.application.ChatSessionNotFoundException;
import pe.edu.unsa.menteencasa.soportechat.application.PsicologoNoEncontradoException;

import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Traduce excepciones de dominio y aplicación de BC3 a códigos HTTP adecuados.
 */
@RestControllerAdvice(assignableTypes = SupportChatController.class)
public class SupportChatExceptionHandler {

    private static final String KEY_CODIGO = "codigo";
    private static final String KEY_ERROR = "error";
    private static final String KEY_MENSAJE = "mensaje";

    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class, NullPointerException.class})
    public ResponseEntity<Map<String, String>> handleBadRequest(RuntimeException ex) {
        String mensaje = ex.getMessage() != null ? ex.getMessage() : "Solicitud invalida";
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of(
                        KEY_CODIGO, "SOLICITUD_INVALIDA",
                        KEY_ERROR, mensaje,
                        KEY_MENSAJE, mensaje
                ));
    }

    @ExceptionHandler(AccesoDenegadoException.class)
    public ResponseEntity<Map<String, String>> handleForbidden(AccesoDenegadoException ex) {
        String mensaje = ex.getMessage() != null ? ex.getMessage() : "Acceso denegado";
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of(
                        KEY_CODIGO, "ACCESO_DENEGADO",
                        KEY_ERROR, mensaje,
                        KEY_MENSAJE, mensaje
                ));
    }

    @ExceptionHandler({
            ChatSessionNotFoundException.class,
            PsicologoNoEncontradoException.class,
            NoSuchElementException.class
    })
    public ResponseEntity<Map<String, String>> handleNotFound(RuntimeException ex) {
        String mensaje = ex.getMessage() != null ? ex.getMessage() : "Recurso no encontrado";
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of(
                        KEY_CODIGO, "NO_ENCONTRADO",
                        KEY_ERROR, mensaje,
                        KEY_MENSAJE, mensaje
                ));
    }
}
