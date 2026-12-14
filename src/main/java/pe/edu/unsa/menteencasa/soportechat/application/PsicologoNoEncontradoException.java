package pe.edu.unsa.menteencasa.soportechat.application;

import java.util.UUID;

/**
 * Excepción lanzada cuando el psicólogo especificado al iniciar una sesión de chat no existe.
 */
public class PsicologoNoEncontradoException extends RuntimeException {

    public PsicologoNoEncontradoException(UUID psychologistId) {
        super("No existe un psicologo registrado con el id indicado: " + psychologistId);
    }

    public PsicologoNoEncontradoException(String message) {
        super(message);
    }
}
