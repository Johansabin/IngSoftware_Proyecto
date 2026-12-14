package pe.edu.unsa.menteencasa.autenticacion.infrastructure;

import pe.edu.unsa.menteencasa.autenticacion.application.PasswordHasherPort;
import pe.edu.unsa.menteencasa.autenticacion.domain.RolUsuario;
import pe.edu.unsa.menteencasa.autenticacion.domain.Sesion;
import pe.edu.unsa.menteencasa.autenticacion.domain.Usuario;
import pe.edu.unsa.menteencasa.autenticacion.domain.UsuarioRepository;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Repositorio en memoria de usuarios con precarga de las cuentas institucionales iniciales.
 */
public class InMemoryUsuarioRepository implements UsuarioRepository {

    private static final String CLAVE_PSICOLOGO_DEMO = "Psico123*";

    private final Map<UUID, Usuario> usuariosPorId = new ConcurrentHashMap<>();
    private final Map<String, UUID> idsPorCodigo = new ConcurrentHashMap<>();

    public InMemoryUsuarioRepository(PasswordHasherPort passwordHasher) {
        Objects.requireNonNull(passwordHasher, "passwordHasher es obligatorio");
        precargarUsuariosIniciales(passwordHasher);
    }

    private void precargarUsuariosIniciales(PasswordHasherPort passwordHasher) {
        guardar(new Usuario(
                Sesion.generarEstudianteIdDeterministico("20214567"),
                "20214567",
                "Diego Canqui",
                passwordHasher.hashear("Password123*"),
                RolUsuario.ESTUDIANTE,
                true
        ));
        guardar(new Usuario(
                Sesion.generarEstudianteIdDeterministico("20261234"),
                "20261234",
                "Diego Villanueva",
                passwordHasher.hashear("password"),
                RolUsuario.ESTUDIANTE,
                true
        ));
        guardar(new Usuario(
                UUID.fromString("11111111-1111-1111-1111-111111111111"),
                "10000001",
                "Dr. Rodrigo Rogers Maslow",
                passwordHasher.hashear(CLAVE_PSICOLOGO_DEMO),
                RolUsuario.PSICOLOGO,
                true
        ));
        guardar(new Usuario(
                UUID.fromString("22222222-2222-2222-2222-222222222222"),
                "10000002",
                "Dr. Johan Jung Erikson",
                passwordHasher.hashear(CLAVE_PSICOLOGO_DEMO),
                RolUsuario.PSICOLOGO,
                true
        ));
        guardar(new Usuario(
                UUID.fromString("44444444-4444-4444-4444-444444444444"),
                "10000003",
                "Dr. Luis Pavlov Skinner",
                passwordHasher.hashear(CLAVE_PSICOLOGO_DEMO),
                RolUsuario.PSICOLOGO,
                true
        ));
    }

    @Override
    public void guardar(Usuario usuario) {
        Objects.requireNonNull(usuario, "El usuario no puede ser nulo.");
        usuariosPorId.put(usuario.getId(), usuario);
        idsPorCodigo.put(usuario.getCodigoUniversitario(), usuario.getId());
    }

    @Override
    public Optional<Usuario> buscarPorId(UUID id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(usuariosPorId.get(id));
    }

    @Override
    public Optional<Usuario> buscarPorCodigo(String codigoUniversitario) {
        if (codigoUniversitario == null || codigoUniversitario.isBlank()) {
            return Optional.empty();
        }
        UUID id = idsPorCodigo.get(codigoUniversitario.trim());
        return id == null ? Optional.empty() : buscarPorId(id);
    }

    @Override
    public boolean existePorCodigo(String codigoUniversitario) {
        if (codigoUniversitario == null || codigoUniversitario.isBlank()) {
            return false;
        }
        return idsPorCodigo.containsKey(codigoUniversitario.trim());
    }
}
