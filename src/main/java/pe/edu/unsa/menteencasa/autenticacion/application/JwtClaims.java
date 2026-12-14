package pe.edu.unsa.menteencasa.autenticacion.application;

import java.util.UUID;

public record JwtClaims(
        UUID tokenId,
        UUID estudianteId,
        String codigoUniversitario,
        String rol,
        long issuedAtEpochSeconds,
        long expiresAtEpochSeconds
) {}
