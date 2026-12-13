package pe.edu.unsa.menteencasa.autenticacion.api;

public record AuthErrorResponse(String codigo, String mensaje, String error) {
    public static AuthErrorResponse of(String codigo, String mensaje) {
        return new AuthErrorResponse(codigo, mensaje, mensaje);
    }
}
