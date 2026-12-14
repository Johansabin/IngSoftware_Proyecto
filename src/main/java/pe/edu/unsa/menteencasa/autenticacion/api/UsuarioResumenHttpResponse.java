package pe.edu.unsa.menteencasa.autenticacion.api;

import java.util.UUID;

public record UsuarioResumenHttpResponse(
        UUID id,
        String codigoUniversitario,
        String nombreCompleto,
        String rol,
        boolean activo
) {}
