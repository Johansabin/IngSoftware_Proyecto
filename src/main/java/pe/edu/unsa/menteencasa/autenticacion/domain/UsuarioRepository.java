package pe.edu.unsa.menteencasa.autenticacion.domain;

import java.util.Optional;
import java.util.UUID;

/**
 * Repositorio de dominio para la gestión de usuarios registrados.
 */
public interface UsuarioRepository {

    void guardar(Usuario usuario);

    Optional<Usuario> buscarPorId(UUID id);

    Optional<Usuario> buscarPorCodigo(String codigoUniversitario);

    boolean existePorCodigo(String codigoUniversitario);
}
