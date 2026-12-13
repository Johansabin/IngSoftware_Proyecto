package pe.edu.unsa.menteencasa.autenticacion.domain;

import java.util.Optional;
import java.util.UUID;

public interface SesionRepository {
    void guardar(Sesion sesion);
    Optional<Sesion> buscarPorId(UUID id);
    Optional<Sesion> buscarActivaPorCodigo(String codigoUsuario);
}
