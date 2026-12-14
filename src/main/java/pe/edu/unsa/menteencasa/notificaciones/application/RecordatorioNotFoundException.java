package pe.edu.unsa.menteencasa.notificaciones.application;

import java.util.UUID;

/**
 * Excepción de aplicación lanzada cuando no existe un recordatorio con el identificador solicitado.
 */
public class RecordatorioNotFoundException extends RuntimeException {

    public RecordatorioNotFoundException(UUID id) {
        super("No se encontró el recordatorio con id: " + id);
    }
}
