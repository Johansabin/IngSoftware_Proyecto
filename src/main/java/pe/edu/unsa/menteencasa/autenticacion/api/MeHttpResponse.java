package pe.edu.unsa.menteencasa.autenticacion.api;

import java.util.UUID;

public record MeHttpResponse(
        boolean autenticado,
        UUID estudianteId,
        String codigoUniversitario,
        UUID tokenId,
        long expiraEn
) {}
