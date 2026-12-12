package pe.edu.unsa.menteencasa.seguimiento.api;

/**
 * Representación JSON estándar de error para la API de Seguimiento Emocional.
 */
public record ErrorResponse(
        String codigo,
        String mensaje
) {
}
