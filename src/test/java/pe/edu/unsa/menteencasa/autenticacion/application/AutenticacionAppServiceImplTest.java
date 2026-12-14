package pe.edu.unsa.menteencasa.autenticacion.application;

import org.junit.jupiter.api.Test;
import pe.edu.unsa.menteencasa.autenticacion.domain.AutenticacionException;
import pe.edu.unsa.menteencasa.autenticacion.infrastructure.*;
import static org.junit.jupiter.api.Assertions.*;

class AutenticacionAppServiceImplTest {
    @Test
    void iniciarYRevocarSesionConJwt() {
        InMemorySesionRepository repo = new InMemorySesionRepository();
        HmacJwtTokenProvider jwt = new HmacJwtTokenProvider("MenteEnCasaUNSA2026ClaveSecretaJWTMuySeguraParaHS256!", 3600);
        AutenticacionAppServiceImpl service = new AutenticacionAppServiceImpl(repo, jwt);

        LoginResult r1 = service.iniciarSesion(new LoginCommand("20214567", "Password123*", "127.0.0.1"));
        assertNotNull(r1.token());
        assertEquals("20214567", service.obtenerUsuarioAutenticado(r1.token()).codigoUniversitario());

        String tokenRevocado = r1.token();
        service.cerrarSesion(tokenRevocado, r1.sessionId());
        assertThrows(AutenticacionException.class, () -> service.obtenerUsuarioAutenticado(tokenRevocado));
    }
}
