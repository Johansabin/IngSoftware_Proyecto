package pe.edu.unsa.menteencasa.autenticacion.application;

import java.util.Optional;
import java.util.UUID;

/**
 * Contrato público de consulta de usuarios expuesto por Autenticación hacia otros Bounded Contexts.
 */
public interface UsuarioConsultaApi {

    Optional<UsuarioResumenDto> buscarResumenPorId(UUID usuarioId);
}
