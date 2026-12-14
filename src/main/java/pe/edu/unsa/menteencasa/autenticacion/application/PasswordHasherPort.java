package pe.edu.unsa.menteencasa.autenticacion.application;

/**
 * Puerto de aplicación para el cifrado unidireccional (hash con sal) y verificación de contraseñas.
 */
public interface PasswordHasherPort {

    String hashear(String contrasenaPlana);

    boolean verificar(String contrasenaPlana, String hashAlmacenado);
}
