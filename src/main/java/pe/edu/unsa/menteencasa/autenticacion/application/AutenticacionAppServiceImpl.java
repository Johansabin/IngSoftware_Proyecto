package pe.edu.unsa.menteencasa.autenticacion.application;

import pe.edu.unsa.menteencasa.autenticacion.domain.*;
import java.util.*;

public class AutenticacionAppServiceImpl implements AutenticacionAppService {
    private static final int LONGITUD_MINIMA_CONTRASENA = 6;
    private final SesionRepository sesionRepository;
    private final JwtTokenPort jwtTokenPort;

    public AutenticacionAppServiceImpl(SesionRepository sesionRepository, JwtTokenPort jwtTokenPort) {
        this.sesionRepository = Objects.requireNonNull(sesionRepository, "sesionRepository es obligatorio");
        this.jwtTokenPort = Objects.requireNonNull(jwtTokenPort, "jwtTokenPort es obligatorio");
    }

    @Override
    public LoginResult iniciarSesion(LoginCommand command) {
        if (command == null) throw new IllegalArgumentException("La solicitud de inicio de sesión es obligatoria.");
        CredencialesInstitucionales credenciales = new CredencialesInstitucionales(
                command.codigoUniversitario(), command.contrasena()
        );
        credenciales.validarFormato();
        if (credenciales.getHashContrasena().trim().length() < LONGITUD_MINIMA_CONTRASENA) {
            throw new AutenticacionException("Credenciales institucionales inválidas.");
        }
        String ip = (command.ipOrigen() == null || command.ipOrigen().isBlank()) ? "127.0.0.1" : command.ipOrigen().trim();
        sesionRepository.buscarActivaPorCodigo(credenciales.getCodigoUniversitario()).ifPresent(previa -> {
            previa.desactivar();
            sesionRepository.guardar(previa);
        });
        Sesion nueva = SesionFactory.registrarSesion(credenciales.getCodigoUniversitario(), ip);
        sesionRepository.guardar(nueva);
        String token = jwtTokenPort.generarToken(nueva.getEstudianteId(), nueva.getCodigoUsuario());
        return new LoginResult(
                token, "Bearer", jwtTokenPort.getExpirationSeconds(),
                nueva.getId(), nueva.getEstudianteId(), nueva.getCodigoUsuario(),
                nueva.getFechaInicio(), nueva.isActiva()
        );
    }

    @Override
    public void cerrarSesion(String bearerToken, UUID sessionId) {
        boolean tieneToken = bearerToken != null && !bearerToken.isBlank();
        if (!tieneToken && sessionId == null) {
            throw new IllegalArgumentException("Debe proporcionar un token Bearer o un sessionId válido.");
        }
        if (tieneToken) {
            JwtClaims claims = jwtTokenPort.validarToken(bearerToken)
                    .orElseThrow(() -> new AutenticacionException("Token JWT inválido o expirado."));
            jwtTokenPort.revocarToken(bearerToken);
            sesionRepository.buscarActivaPorCodigo(claims.codigoUniversitario()).ifPresent(s -> {
                s.desactivar();
                sesionRepository.guardar(s);
            });
        }
        if (sessionId != null) {
            Optional<Sesion> opt = sesionRepository.buscarPorId(sessionId);
            if (opt.isEmpty() && !tieneToken) {
                throw new SesionNoEncontradaException("No se encontró la sesión con ID: " + sessionId);
            }
            opt.ifPresent(s -> {
                s.desactivar();
                sesionRepository.guardar(s);
            });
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
        if (listaSesiones == null || codigoUsuario == null) return Collections.emptyList();
        return listaSesiones.stream()
                .filter(Sesion::isActiva)
                .filter(s -> s.getCodigoUsuario().equals(codigoUsuario))
                .toList();
    }
}
