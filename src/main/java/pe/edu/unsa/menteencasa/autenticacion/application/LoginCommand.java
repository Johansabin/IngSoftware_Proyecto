package pe.edu.unsa.menteencasa.autenticacion.application;

public record LoginCommand(String codigoUniversitario, String contrasena, String ipOrigen) {}
