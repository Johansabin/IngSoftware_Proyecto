package pe.edu.unsa.menteencasa.autenticacion.application;

import java.util.Optional;
import java.util.UUID;

public interface JwtTokenPort {
    String generarToken(UUID estudianteId, String codigoUniversitario, String rol);
    Optional<JwtClaims> validarToken(String token);
    void revocarToken(String token);
    long getExpirationSeconds();
}
