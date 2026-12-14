package pe.edu.unsa.menteencasa.autenticacion.api;

public class RegistrarUsuarioHttpRequest {
    private String codigoUniversitario;
    private String nombreCompleto;
    private String contrasena;
    private String rol;

    public RegistrarUsuarioHttpRequest() {
    }

    public RegistrarUsuarioHttpRequest(
            String codigoUniversitario,
            String nombreCompleto,
            String contrasena,
            String rol
    ) {
        this.codigoUniversitario = codigoUniversitario;
        this.nombreCompleto = nombreCompleto;
        this.contrasena = contrasena;
        this.rol = rol;
    }

    public String getCodigoUniversitario() {
        return codigoUniversitario;
    }

    public void setCodigoUniversitario(String codigoUniversitario) {
        this.codigoUniversitario = codigoUniversitario;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }
}
