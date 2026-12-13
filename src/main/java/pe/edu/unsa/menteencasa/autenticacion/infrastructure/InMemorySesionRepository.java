package pe.edu.unsa.menteencasa.autenticacion.infrastructure;

import pe.edu.unsa.menteencasa.autenticacion.domain.Sesion;
import pe.edu.unsa.menteencasa.autenticacion.domain.SesionRepository;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class InMemorySesionRepository implements SesionRepository {
    private final Map<UUID, Sesion> sesiones = new ConcurrentHashMap<>();

    @Override
    public void guardar(Sesion sesion) {
        Objects.requireNonNull(sesion, "La sesión no puede ser nula.");
        sesiones.put(sesion.getId(), sesion);
    }

    @Override
    public Optional<Sesion> buscarPorId(UUID id) {
        Objects.requireNonNull(id, "El ID de la sesión no puede ser nulo.");
        return Optional.ofNullable(sesiones.get(id));
    }

    @Override
    public Optional<Sesion> buscarActivaPorCodigo(String codigoUsuario) {
        if (codigoUsuario == null || codigoUsuario.isBlank()) return Optional.empty();
        return sesiones.values().stream()
                .filter(s -> s.isActiva() && codigoUsuario.equals(s.getCodigoUsuario()))
                .findFirst();
    }

    public void limpiar() { sesiones.clear(); }
    public int contar() { return sesiones.size(); }
}
