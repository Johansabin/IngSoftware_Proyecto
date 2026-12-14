package pe.edu.unsa.menteencasa.autenticacion.application;

/**
 * Excepción lanzada al intentar registrar un usuario con un código universitario ya existente (HTTP 409).
 */
public class UsuarioYaExisteException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public UsuarioYaExisteException(String mensaje) {
        super(mensaje);
    }
}
