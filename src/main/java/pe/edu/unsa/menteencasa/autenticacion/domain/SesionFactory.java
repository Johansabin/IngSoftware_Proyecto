package pe.edu.unsa.menteencasa.autenticacion.domain;

public final class SesionFactory {
    private SesionFactory() {}
    public static Sesion registrarSesion(String codigoUsuario) { return new Sesion(codigoUsuario); }
    public static Sesion registrarSesion(String codigoUsuario, String ipOrigen) { return new Sesion(codigoUsuario, ipOrigen); }
}
