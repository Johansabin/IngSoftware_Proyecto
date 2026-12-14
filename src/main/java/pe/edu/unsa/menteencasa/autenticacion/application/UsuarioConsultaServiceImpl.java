package pe.edu.unsa.menteencasa.autenticacion.application;

import pe.edu.unsa.menteencasa.autenticacion.domain.UsuarioRepository;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Implementación de la consulta pública de usuarios delegando en {@link UsuarioRepository}.
 */
public class UsuarioConsultaServiceImpl implements UsuarioConsultaApi {

    private final UsuarioRepository usuarioRepository;

    public UsuarioConsultaServiceImpl(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = Objects.requireNonNull(usuarioRepository, "usuarioRepository es obligatorio");
    }

    @Override
    public Optional<UsuarioResumenDto> buscarResumenPorId(UUID usuarioId) {
        if (usuarioId == null) {
            return Optional.empty();
        }
        return usuarioRepository.buscarPorId(usuarioId)
                .map(u -> new UsuarioResumenDto(
                        u.getId(),
                        u.getCodigoUniversitario(),
                        u.getNombreCompleto(),
                        u.getRol().name(),
                        u.isActivo()
                ));
    }
}
