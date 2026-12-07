package pe.edu.unsa.menteencasa.notificaciones.domain;

import java.util.List;
import java.util.UUID;

/**
 * Puerto del dominio para persistir {@link Recordatorio}.
 */
public interface RecordatorioRepository {

    void adicionar(Recordatorio recordatorio);

    void eliminar(UUID id);

    Recordatorio buscar(UUID id);

    List<Recordatorio> listarPorEstudiante(UUID estudianteId);
}
