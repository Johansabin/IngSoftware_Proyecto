package pe.edu.unsa.menteencasa.notificaciones.api;

import pe.edu.unsa.menteencasa.notificaciones.domain.Recordatorio;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Representación HTTP de un {@link Recordatorio}.
 */
public record RecordatorioResponse(
        UUID id,
        UUID estudianteId,
        String mensaje,
        LocalDateTime fechaProgramada,
        boolean activo
) {

    public RecordatorioResponse(Recordatorio recordatorio) {
        this(
                recordatorio.getId(),
                recordatorio.getEstudianteId(),
                recordatorio.getMensaje(),
                recordatorio.getFechaProgramada(),
                recordatorio.isActivo());
    }
}
