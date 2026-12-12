package pe.edu.unsa.menteencasa.notificaciones.application;

import pe.edu.unsa.menteencasa.notificaciones.domain.Recordatorio;

import java.util.List;
import java.util.UUID;

/**
 * Casos de uso del módulo de Notificaciones.
 */
public interface RecordatorioAppService {

    UUID crearRecordatorio(CrearRecordatorioRequest request);

    Recordatorio obtenerRecordatorio(UUID id);

    List<Recordatorio> listarPorEstudiante(UUID estudianteId);

    Recordatorio desactivarRecordatorio(UUID id);

    void eliminarRecordatorio(UUID id);
}
