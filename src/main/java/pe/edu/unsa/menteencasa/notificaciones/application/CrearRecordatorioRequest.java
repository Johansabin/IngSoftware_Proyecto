package pe.edu.unsa.menteencasa.notificaciones.application;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Comando de aplicación para programar un nuevo recordatorio.
 */
public record CrearRecordatorioRequest(
        UUID estudianteId,
        String mensaje,
        LocalDateTime fechaProgramada
) {
}
