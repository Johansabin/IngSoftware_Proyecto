package pe.edu.unsa.menteencasa.autenticacion.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import pe.edu.unsa.menteencasa.autenticacion.application.SesionNoEncontradaException;
import pe.edu.unsa.menteencasa.autenticacion.domain.AutenticacionException;

@RestControllerAdvice(assignableTypes = AutenticacionController.class)
public class AutenticacionExceptionHandler {
    @ExceptionHandler({IllegalArgumentException.class, HttpMessageNotReadableException.class})
    public ResponseEntity<AuthErrorResponse> handle400(Exception ex) {
        String msg = (ex instanceof IllegalArgumentException && ex.getMessage() != null)
                ? ex.getMessage() : "Solicitud de autenticación inválida.";
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(AuthErrorResponse.of("SOLICITUD_INVALIDA", msg));
    }

    @ExceptionHandler(AutenticacionException.class)
    public ResponseEntity<AuthErrorResponse> handle401(AutenticacionException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(AuthErrorResponse.of("NO_AUTORIZADO", ex.getMessage()));
    }

    @ExceptionHandler(SesionNoEncontradaException.class)
    public ResponseEntity<AuthErrorResponse> handle404(SesionNoEncontradaException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(AuthErrorResponse.of("SESION_NO_ENCONTRADA", ex.getMessage()));
    }
}
