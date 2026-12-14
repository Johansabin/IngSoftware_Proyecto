package pe.edu.unsa.menteencasa.autenticacion.application;

import pe.edu.unsa.menteencasa.autenticacion.domain.AutenticacionException;
import pe.edu.unsa.menteencasa.autenticacion.domain.CredencialesInstitucionales;
import pe.edu.unsa.menteencasa.autenticacion.domain.RolUsuario;
import pe.edu.unsa.menteencasa.autenticacion.domain.Sesion;
import pe.edu.unsa.menteencasa.autenticacion.domain.SesionFactory;
import pe.edu.unsa.menteencasa.autenticacion.domain.SesionRepository;
import pe.edu.unsa.menteencasa.autenticacion.domain.Usuario;
import pe.edu.unsa.menteencasa.autenticacion.domain.UsuarioRepository;
import pe.edu.unsa.menteencasa.comun.AccesoDenegadoException;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public class AutenticacionAppServiceImpl implements AutenticacionAppService {

    private static final int LONGITUD_MINIMA_CONTRASENA = 6;
    private static final String MENSAJE_CREDENCIALES_INVALIDAS = "Credenciales institucionales inválidas.";

    private final SesionRepository sesionRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordHasherPort passwordHasher;
    private final JwtTokenPort jwtTokenPort;

    public AutenticacionAppServiceImpl(
            SesionRepository sesionRepository,
            UsuarioRepository usuarioRepository,
            PasswordHasherPort passwordHasher,
            JwtTokenPort jwtTokenPort
    ) {
        this.sesionRepository = Objects.requireNonNull(sesionRepository, "sesionRepository es obligatorio");
        this.usuarioRepository = Objects.requireNonNull(usuarioRepository, "usuarioRepository es obligatorio");
        this.passwordHasher = Objects.requireNonNull(passwordHasher, "passwordHasher es obligatorio");
        this.jwtTokenPort = Objects.requireNonNull(jwtTokenPort, "jwtTokenPort es obligatorio");
    }

    @Override
    public UsuarioResumenDto registrarUsuario(RegistrarUsuarioCommand command) {
        if (command == null) {
            throw new IllegalArgumentException("La solicitud de registro es obligatoria.");
        }
        CredencialesInstitucionales credenciales = new CredencialesInstitucionales(
                command.codigoUniversitario(),
                command.contrasena()
        );
        credenciales.validarFormato();
        validarLongitudContrasena(command.contrasena());
        if (command.nombreCompleto() == null || command.nombreCompleto().isBlank()) {
            throw new IllegalArgumentException("El nombre completo es obligatorio.");
        }
        RolUsuario rol = RolUsuario.desdeTexto(command.rol());
        String codigo = credenciales.getCodigoUniversitario();
        if (usuarioRepository.existePorCodigo(codigo)) {
            throw new UsuarioYaExisteException(
                    "Ya existe un usuario registrado con el código universitario: " + codigo);
        }
        String hash = passwordHasher.hashear(command.contrasena());
        Usuario nuevo = new Usuario(codigo, command.nombreCompleto().trim(), hash, rol);
        usuarioRepository.guardar(nuevo);
        return new UsuarioResumenDto(
                nuevo.getId(),
                nuevo.getCodigoUniversitario(),
                nuevo.getNombreCompleto(),
                nuevo.getRol().name(),
                nuevo.isActivo()
        );
    }

    @Override
    public LoginResult iniciarSesion(LoginCommand command) {
        if (command == null) {
            throw new IllegalArgumentException("La solicitud de inicio de sesión es obligatoria.");
        }
        CredencialesInstitucionales credenciales = new CredencialesInstitucionales(
                command.codigoUniversitario(),
                command.contrasena()
        );
        credenciales.validarFormato();
        validarLongitudContrasena(command.contrasena());

        Usuario usuario = usuarioRepository.buscarPorCodigo(credenciales.getCodigoUniversitario())
                .orElseThrow(() -> new AutenticacionException(MENSAJE_CREDENCIALES_INVALIDAS));

        if (!usuario.isActivo()
                || !passwordHasher.verificar(command.contrasena(), usuario.getHashContrasena())) {
            throw new AutenticacionException(MENSAJE_CREDENCIALES_INVALIDAS);
        }

        String ip = (command.ipOrigen() == null || command.ipOrigen().isBlank())
                ? "127.0.0.1"
                : command.ipOrigen().trim();

        sesionRepository.buscarActivaPorCodigo(usuario.getCodigoUniversitario()).ifPresent(previa -> {
            previa.desactivar();
            sesionRepository.guardar(previa);
        });

        Sesion nueva = SesionFactory.registrarSesion(usuario.getId(), usuario.getCodigoUniversitario(), ip);
        sesionRepository.guardar(nueva);

        String token = jwtTokenPort.generarToken(
                usuario.getId(),
                usuario.getCodigoUniversitario(),
                usuario.getRol().name()
        );

        return new LoginResult(
                token,
                "Bearer",
                jwtTokenPort.getExpirationSeconds(),
                nueva.getId(),
                usuario.getId(),
                usuario.getCodigoUniversitario(),
                usuario.getNombreCompleto(),
                usuario.getRol().name(),
                nueva.getFechaInicio(),
                nueva.isActiva()
        );
    }

    @Override
    public void cerrarSesion(String bearerToken, UUID sessionId) {
        boolean tieneToken = bearerToken != null && !bearerToken.isBlank();
        if (!tieneToken && sessionId == null) {
            throw new IllegalArgumentException("Debe proporcionar un token Bearer o un sessionId válido.");
        }

        JwtClaims claims = null;
        if (tieneToken) {
            claims = jwtTokenPort.validarToken(bearerToken)
                    .orElseThrow(() -> new AutenticacionException("Token JWT inválido o expirado."));
        }

        // Validar existencia (404) y propiedad (403) antes de revocar el token o mutar sesiones.
        Sesion sesionObjetivo = null;
        if (sessionId != null) {
            sesionObjetivo = sesionRepository.buscarPorId(sessionId)
                    .orElseThrow(() -> new SesionNoEncontradaException(
                            "No se encontró la sesión con ID: " + sessionId));
            if (claims != null && !sesionObjetivo.getEstudianteId().equals(claims.estudianteId())) {
                throw new AccesoDenegadoException("No tienes permiso para cerrar la sesión de otro usuario.");
            }
        }

        if (claims != null) {
            jwtTokenPort.revocarToken(bearerToken);
            sesionRepository.buscarActivaPorCodigo(claims.codigoUniversitario()).ifPresent(s -> {
                s.desactivar();
                sesionRepository.guardar(s);
            });
        }

        if (sesionObjetivo != null && sesionObjetivo.isActiva()) {
            sesionObjetivo.desactivar();
            sesionRepository.guardar(sesionObjetivo);
        }
    }

    @Override
    public JwtClaims obtenerUsuarioAutenticado(String bearerToken) {
        if (bearerToken == null || bearerToken.isBlank()) {
            throw new AutenticacionException("Token JWT ausente.");
        }
        return jwtTokenPort.validarToken(bearerToken)
                .orElseThrow(() -> new AutenticacionException("Token JWT inválido o expirado."));
    }

    @Override
    public List<Sesion> obtenerSesionesActivasPorUsuario(List<Sesion> listaSesiones, String codigoUsuario) {
        if (listaSesiones == null || codigoUsuario == null) {
            return Collections.emptyList();
        }
        return listaSesiones.stream()
                .filter(Sesion::isActiva)
                .filter(s -> s.getCodigoUsuario().equals(codigoUsuario))
                .toList();
    }

    private void validarLongitudContrasena(String contrasena) {
        if (contrasena == null || contrasena.trim().length() < LONGITUD_MINIMA_CONTRASENA) {
            throw new IllegalArgumentException(
                    "La contraseña debe tener al menos " + LONGITUD_MINIMA_CONTRASENA + " caracteres.");
        }
    }
}
