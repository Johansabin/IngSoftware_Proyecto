package pe.edu.unsa.menteencasa.autenticacion.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import pe.edu.unsa.menteencasa.autenticacion.application.SesionNoEncontradaException;
import pe.edu.unsa.menteencasa.autenticacion.application.UsuarioYaExisteException;
import pe.edu.unsa.menteencasa.autenticacion.domain.AutenticacionException;
import pe.edu.unsa.menteencasa.comun.AccesoDenegadoException;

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

    @ExceptionHandler(AccesoDenegadoException.class)
    public ResponseEntity<AuthErrorResponse> handle403(AccesoDenegadoException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(AuthErrorResponse.of("ACCESO_DENEGADO", ex.getMessage()));
    }

    @ExceptionHandler(SesionNoEncontradaException.class)
    public ResponseEntity<AuthErrorResponse> handle404(SesionNoEncontradaException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(AuthErrorResponse.of("SESION_NO_ENCONTRADA", ex.getMessage()));
    }

    @ExceptionHandler(UsuarioYaExisteException.class)
    public ResponseEntity<AuthErrorResponse> handle409(UsuarioYaExisteException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(AuthErrorResponse.of("USUARIO_YA_EXISTE", ex.getMessage()));
    }
}
