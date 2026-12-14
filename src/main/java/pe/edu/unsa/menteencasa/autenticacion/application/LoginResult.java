package pe.edu.unsa.menteencasa.autenticacion.application;

import java.time.LocalDateTime;
import java.util.UUID;

public record LoginResult(
        String token,
        String tokenType,
        long expiresIn,
        UUID sessionId,
        UUID estudianteId,
        String codigoUniversitario,
        LocalDateTime fechaInicio,
        boolean activa
) {}
