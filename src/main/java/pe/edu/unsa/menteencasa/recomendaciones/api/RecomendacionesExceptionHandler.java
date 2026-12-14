package pe.edu.unsa.menteencasa.recomendaciones.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import pe.edu.unsa.menteencasa.comun.AccesoDenegadoException;
import pe.edu.unsa.menteencasa.recomendaciones.application.RecomendacionNotFoundException;
import pe.edu.unsa.menteencasa.recomendaciones.domain.RecomendacionInvalidaException;

/**
 * Traduce las excepciones de BC4 a respuestas HTTP. Solo aplica a los
 * controllers de este paquete, para no interferir con otros módulos.
 */
@RestControllerAdvice(basePackageClasses = RecomendacionController.class)
public class RecomendacionesExceptionHandler {

    @ExceptionHandler(RecomendacionInvalidaException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ProblemDetail manejarInvalida(RecomendacionInvalidaException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(RecomendacionNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ProblemDetail manejarNoEncontrada(RecomendacionNotFoundException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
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