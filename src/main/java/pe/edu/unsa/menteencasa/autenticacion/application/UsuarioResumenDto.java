package pe.edu.unsa.menteencasa.autenticacion.application;

import java.util.UUID;

/**
 * DTO público inter-módulo con el resumen no sensible de un usuario registrado.
 */
public record UsuarioResumenDto(
        UUID id,
        String codigoUniversitario,
        String nombreCompleto,
        String rol,
        boolean activo
) {}
