package pe.edu.unsa.menteencasa.autenticacion.application;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pe.edu.unsa.menteencasa.autenticacion.domain.AutenticacionException;
import pe.edu.unsa.menteencasa.autenticacion.domain.RolUsuario;
import pe.edu.unsa.menteencasa.autenticacion.domain.Sesion;
import pe.edu.unsa.menteencasa.autenticacion.domain.Usuario;
import pe.edu.unsa.menteencasa.autenticacion.infrastructure.HmacJwtTokenProvider;
import pe.edu.unsa.menteencasa.autenticacion.infrastructure.InMemorySesionRepository;
import pe.edu.unsa.menteencasa.autenticacion.infrastructure.InMemoryUsuarioRepository;
import pe.edu.unsa.menteencasa.autenticacion.infrastructure.Pbkdf2PasswordHasher;
import pe.edu.unsa.menteencasa.comun.AccesoDenegadoException;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class AutenticacionAppServiceImplTest {

    private InMemorySesionRepository sesionRepo;
    private Pbkdf2PasswordHasher hasher;
    private InMemoryUsuarioRepository usuarioRepo;
    private HmacJwtTokenProvider jwt;
    private AutenticacionAppServiceImpl service;
    private UsuarioConsultaApi usuarioConsultaApi;

    @BeforeEach
    void setUp() {
        sesionRepo = new InMemorySesionRepository();
        hasher = new Pbkdf2PasswordHasher();
        usuarioRepo = new InMemoryUsuarioRepository(hasher);
        jwt = new HmacJwtTokenProvider("MenteEnCasaUNSA2026ClaveSecretaJWTMuySeguraParaHS256!", 3600);
        service = new AutenticacionAppServiceImpl(sesionRepo, usuarioRepo, hasher, jwt);
        usuarioConsultaApi = new UsuarioConsultaServiceImpl(usuarioRepo);
    }

    @Test
    void iniciarYRevocarSesionConJwtYRolReal() {
        LoginResult r1 = service.iniciarSesion(new LoginCommand("20214567", "Password123*", "127.0.0.1"));
        assertNotNull(r1.token());
        assertEquals("Diego Canqui", r1.nombreCompleto());
        assertEquals("ESTUDIANTE", r1.rol());

        JwtClaims claims = service.obtenerUsuarioAutenticado(r1.token());
        assertEquals("20214567", claims.codigoUniversitario());
        assertEquals("ESTUDIANTE", claims.rol());

        String tokenRevocado = r1.token();
        service.cerrarSesion(tokenRevocado, r1.sessionId());
        assertThrows(AutenticacionException.class, () -> service.obtenerUsuarioAutenticado(tokenRevocado));
    }

    @Test
    void loginRechazaUsuarioInexistenteContrasenaIncorrectaEInactivoConMensajeGenerico() {
        LoginCommand cmdNoExiste = new LoginCommand("99999999", "Password123*", "127.0.0.1");
        AutenticacionException exNoExiste = assertThrows(AutenticacionException.class,
                () -> service.iniciarSesion(cmdNoExiste));

        LoginCommand cmdClaveMala = new LoginCommand("20214567", "ClaveIncorrecta", "127.0.0.1");
        AutenticacionException exClaveMala = assertThrows(AutenticacionException.class,
                () -> service.iniciarSesion(cmdClaveMala));

        Usuario inactivo = new Usuario(
                UUID.randomUUID(),
                "20249999",
                "Usuario Inactivo",
                hasher.hashear("ClaveValida1"),
                RolUsuario.ESTUDIANTE,
                false
        );
        usuarioRepo.guardar(inactivo);
        LoginCommand cmdInactivo = new LoginCommand("20249999", "ClaveValida1", "127.0.0.1");
        AutenticacionException exInactivo = assertThrows(AutenticacionException.class,
                () -> service.iniciarSesion(cmdInactivo));

        assertEquals(exNoExiste.getMessage(), exClaveMala.getMessage());
        assertEquals(exNoExiste.getMessage(), exInactivo.getMessage());
    }

    @Test
    void registrarUsuarioYLuegoIniciarSesionYRechazarDuplicado() {
        UsuarioResumenDto creado = service.registrarUsuario(
                new RegistrarUsuarioCommand("20251234", "Lucia Torres", "Clave2025*", "ESTUDIANTE"));
        assertEquals("20251234", creado.codigoUniversitario());
        assertEquals("Lucia Torres", creado.nombreCompleto());
        assertEquals("ESTUDIANTE", creado.rol());
        assertTrue(creado.activo());

        LoginResult login = service.iniciarSesion(new LoginCommand("20251234", "Clave2025*", "127.0.0.1"));
        assertEquals(creado.id(), login.estudianteId());

        RegistrarUsuarioCommand cmdDuplicado = new RegistrarUsuarioCommand(
                "20251234", "Otra Persona", "Clave2025*", "ESTUDIANTE");
        assertThrows(UsuarioYaExisteException.class, () -> service.registrarUsuario(cmdDuplicado));
    }

    @Test
    void cerrarSesionAjenaLanza403SinMutarEstadoEInexistenteLanza404() {
        LoginResult loginEst = service.iniciarSesion(new LoginCommand("20214567", "Password123*", "127.0.0.1"));
        LoginResult loginPsico = service.iniciarSesion(new LoginCommand("10000001", "Psico123*", "127.0.0.1"));
        String tokenEst = loginEst.token();
        UUID sesionPsicoId = loginPsico.sessionId();

        assertThrows(AccesoDenegadoException.class,
                () -> service.cerrarSesion(tokenEst, sesionPsicoId));

        Sesion sesionPsico = sesionRepo.buscarPorId(sesionPsicoId).orElseThrow();
        assertTrue(sesionPsico.isActiva());
        assertEquals("20214567", service.obtenerUsuarioAutenticado(tokenEst).codigoUniversitario());

        UUID idInexistente = UUID.randomUUID();
        assertThrows(SesionNoEncontradaException.class,
                () -> service.cerrarSesion(tokenEst, idInexistente));
    }

    @Test
    void usuarioConsultaApiRetornaResumenSinHashOVacioSiNoExiste() {
        UUID psicoId = UUID.fromString("11111111-1111-1111-1111-111111111111");
        UsuarioResumenDto resumen = usuarioConsultaApi.buscarResumenPorId(psicoId).orElseThrow();
        assertEquals("10000001", resumen.codigoUniversitario());
        assertEquals("Dr. Rodrigo Rogers Maslow", resumen.nombreCompleto());
        assertEquals("PSICOLOGO", resumen.rol());
        assertTrue(resumen.activo());

        assertEquals(Optional.empty(), usuarioConsultaApi.buscarResumenPorId(null));
        assertEquals(Optional.empty(), usuarioConsultaApi.buscarResumenPorId(UUID.randomUUID()));
    }
}
