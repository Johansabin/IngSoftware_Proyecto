package pe.edu.unsa.menteencasa.autenticacion.domain;

import java.util.Locale;

/**
 * Roles institucionales reconocidos por el módulo de Autenticación.
 */
public enum RolUsuario {
    ESTUDIANTE,
    PSICOLOGO;

    /**
     * Convierte una cadena de texto en {@link RolUsuario} de forma insensible a mayúsculas/minúsculas.
     */
    public static RolUsuario desdeTexto(String valor) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("El rol de usuario es obligatorio.");
        }
        try {
            return RolUsuario.valueOf(valor.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Rol inválido. Valores permitidos: ESTUDIANTE, PSICOLOGO.");
        }
    }
}
