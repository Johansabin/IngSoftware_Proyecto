package pe.edu.unsa.menteencasa.seguimiento.infrastructure;

import pe.edu.unsa.menteencasa.seguimiento.domain.BitacoraEmocional;
import pe.edu.unsa.menteencasa.seguimiento.domain.BitacoraEmocionalRepository;
import pe.edu.unsa.menteencasa.seguimiento.domain.Emocion;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Implementacion en memoria y segura ante concurrencia del repositorio
 * de bitacoras emocionales.
 */
public class InMemoryBitacoraEmocionalRepository implements BitacoraEmocionalRepository {

    // "Tabla" bitacoras: estudianteId -> bitacora
    private final ConcurrentMap<UUID, BitacoraEmocional> tablaBitacoras = new ConcurrentHashMap<>();

    @Override
    public void guardar(BitacoraEmocional bitacora) {
        Objects.requireNonNull(bitacora, "La bitacora a guardar no puede ser nula");
        tablaBitacoras.put(bitacora.getEstudianteId(), bitacora);
    }

    @Override
    public Optional<BitacoraEmocional> buscarPorEstudiante(UUID estudianteId) {
        Objects.requireNonNull(estudianteId, "El id del estudiante es obligatorio");
        return Optional.ofNullable(tablaBitacoras.get(estudianteId));
    }

    @Override
    public List<Emocion> buscarPorRangoFecha(UUID estudianteId, LocalDate desde, LocalDate hasta) {
        Objects.requireNonNull(estudianteId, "El id del estudiante es obligatorio");
        Objects.requireNonNull(desde, "La fecha 'desde' es obligatoria");
        Objects.requireNonNull(hasta, "La fecha 'hasta' es obligatoria");
        if (desde.isAfter(hasta)) {
            throw new IllegalArgumentException(
                "La fecha 'desde' (" + desde + ") no puede ser posterior a 'hasta' (" + hasta + ")");
        }

        return buscarPorEstudiante(estudianteId)
            .map(BitacoraEmocional::getRegistros)
            .orElseGet(List::of)
            .stream()
            .filter(emocion -> dentroDeRango(emocion, desde, hasta))
            .toList();
    }

    private static boolean dentroDeRango(Emocion emocion, LocalDate desde, LocalDate hasta) {
        LocalDate fecha = emocion.getFecha();
        return !fecha.isBefore(desde) && !fecha.isAfter(hasta);
    }
}
