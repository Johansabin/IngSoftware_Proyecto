package pe.edu.unsa.menteencasa.notificaciones.infrastructure;

import pe.edu.unsa.menteencasa.notificaciones.domain.Recordatorio;
import pe.edu.unsa.menteencasa.notificaciones.domain.RecordatorioRepository;

import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Adaptador en memoria del puerto {@link RecordatorioRepository}.
 */
public class InMemoryRecordatorioRepository implements RecordatorioRepository {

    private final ConcurrentMap<UUID, Recordatorio> storage = new ConcurrentHashMap<>();

    @Override
    public void adicionar(Recordatorio recordatorio) {
        Objects.requireNonNull(recordatorio, "El recordatorio no puede ser nulo");
        storage.put(recordatorio.getId(), recordatorio);
    }

    @Override
    public void eliminar(UUID id) {
        if (id != null) {
            storage.remove(id);
        }
    }

    @Override
    public Recordatorio buscar(UUID id) {
        return id != null ? storage.get(id) : null;
    }

    @Override
    public List<Recordatorio> listarPorEstudiante(UUID estudianteId) {
        if (estudianteId == null) {
            return List.of();
        }
        return storage.values().stream()
                .filter(r -> r.getEstudianteId().equals(estudianteId))
                .toList();
    }

    public void limpiar() {
        storage.clear();
    }
}
