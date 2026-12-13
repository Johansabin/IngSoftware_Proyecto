package pe.edu.unsa.menteencasa.autenticacion.api;

import java.time.LocalDateTime;
import java.util.UUID;

public record LoginHttpResponse(
        String token,
        String accessToken,
        String tokenType,
        long expiresIn,
        UUID id,
        UUID estudianteId,
        String codigoUsuario,
        String codigoUniversitario,
        LocalDateTime fechaInicio,
        boolean activa
) {}
