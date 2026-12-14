package pe.edu.unsa.menteencasa.notificaciones.application;

import java.util.UUID;

/**
 * Excepción de aplicación lanzada cuando el estudiante destinatario no existe en Autenticación.
 */
public class EstudianteNoEncontradoException extends RuntimeException {

    public EstudianteNoEncontradoException(UUID estudianteId) {
        super("No se encontró el estudiante con id: " + estudianteId);
    }
}
