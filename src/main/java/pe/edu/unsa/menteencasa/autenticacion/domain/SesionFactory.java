package pe.edu.unsa.menteencasa.autenticacion.domain;

import java.util.UUID;

public final class SesionFactory {
    private SesionFactory() {}
    public static Sesion registrarSesion(String codigoUsuario) { return new Sesion(codigoUsuario); }
    public static Sesion registrarSesion(String codigoUsuario, String ipOrigen) { return new Sesion(codigoUsuario, ipOrigen); }
    public static Sesion registrarSesion(UUID estudianteId, String codigoUsuario, String ipOrigen) {
        return new Sesion(estudianteId, codigoUsuario, ipOrigen);
    }
}
