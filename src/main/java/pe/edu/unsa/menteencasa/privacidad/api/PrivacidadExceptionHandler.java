package pe.edu.unsa.menteencasa.privacidad.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import pe.edu.unsa.menteencasa.comun.AccesoDenegadoException;
import pe.edu.unsa.menteencasa.privacidad.application.PoliticaPrivacidadNotFoundException;

@RestControllerAdvice(basePackageClasses = PoliticaPrivacidadController.class)
public class PrivacidadExceptionHandler {

    @ExceptionHandler(PoliticaPrivacidadNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ProblemDetail manejarNoEncontrada(PoliticaPrivacidadNotFoundException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ProblemDetail manejarArgumentoInvalido(IllegalArgumentException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(AccesoDenegadoException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ProblemDetail manejarAccesoDenegado(AccesoDenegadoException ex) {
        String mensaje = ex.getMessage() != null ? ex.getMessage() : "Acceso denegado.";
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, mensaje);
        problem.setProperty("error", "ACCESO_DENEGADO");
        problem.setProperty("mensaje", mensaje);
        return problem;
    }
}