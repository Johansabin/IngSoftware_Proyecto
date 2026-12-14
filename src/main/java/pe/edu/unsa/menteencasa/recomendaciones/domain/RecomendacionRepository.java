package pe.edu.unsa.menteencasa.recomendaciones.domain;

import java.util.List;
import java.util.UUID;
import java.util.Optional;

public interface RecomendacionRepository {
    void guardar(Recomendacion recomendacion);
    void eliminar(UUID id);
    List<Recomendacion> listarTodas();
    List<Recomendacion> buscarPorTipo(String tipo);
    Optional<Recomendacion> buscarPorId(UUID id);
}
