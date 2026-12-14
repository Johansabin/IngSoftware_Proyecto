package pe.edu.unsa.menteencasa.autenticacion.application;

public record RegistrarUsuarioCommand(
        String codigoUniversitario,
        String nombreCompleto,
        String contrasena,
        String rol
) {}
