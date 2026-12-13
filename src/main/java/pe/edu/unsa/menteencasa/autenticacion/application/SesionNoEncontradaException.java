package pe.edu.unsa.menteencasa.autenticacion.application;

public class SesionNoEncontradaException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    public SesionNoEncontradaException(String mensaje) { super(mensaje); }
}
