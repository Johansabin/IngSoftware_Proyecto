package pe.edu.unsa.menteencasa.comun;

/**
 * Excepción de dominio/aplicación lanzada cuando un usuario autenticado
 * intenta acceder o modificar un recurso sin los permisos requeridos (HTTP 403).
 */
public class AccesoDenegadoException extends RuntimeException {

    public AccesoDenegadoException(String message) {
        super(message);
    }

    public AccesoDenegadoException(String message, Throwable cause) {
        super(message, cause);
    }
}
