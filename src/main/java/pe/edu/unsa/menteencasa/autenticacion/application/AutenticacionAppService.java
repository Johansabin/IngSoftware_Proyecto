package pe.edu.unsa.menteencasa.autenticacion.application;

import pe.edu.unsa.menteencasa.autenticacion.domain.Sesion;
import java.util.List;
import java.util.UUID;

public interface AutenticacionAppService {
    UsuarioResumenDto registrarUsuario(RegistrarUsuarioCommand command);
    LoginResult iniciarSesion(LoginCommand command);
    void cerrarSesion(String bearerToken, UUID sessionId);
    JwtClaims obtenerUsuarioAutenticado(String bearerToken);
    List<Sesion> obtenerSesionesActivasPorUsuario(List<Sesion> listaSesiones, String codigoUsuario);
}
