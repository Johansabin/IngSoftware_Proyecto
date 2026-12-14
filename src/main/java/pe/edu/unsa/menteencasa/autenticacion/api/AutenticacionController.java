package pe.edu.unsa.menteencasa.autenticacion.api;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.unsa.menteencasa.autenticacion.application.AutenticacionAppService;
import pe.edu.unsa.menteencasa.autenticacion.application.JwtClaims;
import pe.edu.unsa.menteencasa.autenticacion.application.LoginCommand;
import pe.edu.unsa.menteencasa.autenticacion.application.LoginResult;
import pe.edu.unsa.menteencasa.autenticacion.application.RegistrarUsuarioCommand;
import pe.edu.unsa.menteencasa.autenticacion.application.UsuarioResumenDto;

import java.util.Objects;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/auth")
public class AutenticacionController {

    private static final String BEARER_PREFIX = "Bearer ";
    private final AutenticacionAppService service;

    public AutenticacionController(AutenticacionAppService service) {
        this.service = Objects.requireNonNull(service, "service es obligatorio");
    }

    @PostMapping("/register")
    public ResponseEntity<UsuarioResumenHttpResponse> register(
            @RequestBody(required = false) RegistrarUsuarioHttpRequest req
    ) {
        if (req == null) {
            throw new IllegalArgumentException("El cuerpo de la solicitud es obligatorio.");
        }
        UsuarioResumenDto creado = service.registrarUsuario(new RegistrarUsuarioCommand(
                req.getCodigoUniversitario(),
                req.getNombreCompleto(),
                req.getContrasena(),
                req.getRol()
        ));
        return ResponseEntity.status(HttpStatus.CREATED).body(new UsuarioResumenHttpResponse(
                creado.id(),
                creado.codigoUniversitario(),
                creado.nombreCompleto(),
                creado.rol(),
                creado.activo()
        ));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginHttpResponse> login(@RequestBody(required = false) LoginHttpRequest req) {
        if (req == null) {
            throw new IllegalArgumentException("El cuerpo de la solicitud es obligatorio.");
        }
        LoginResult r = service.iniciarSesion(
                new LoginCommand(req.getCodigoUniversitario(), req.getContrasena(), req.getIpOrigen())
        );
        return ResponseEntity.ok(new LoginHttpResponse(
                r.token(),
                r.token(),
                r.tokenType(),
                r.expiresIn(),
                r.sessionId(),
                r.estudianteId(),
                r.codigoUniversitario(),
                r.codigoUniversitario(),
                r.nombreCompleto(),
                r.rol(),
                r.fechaInicio(),
                r.activa()
        ));
    }

    @GetMapping("/me")
    public ResponseEntity<MeHttpResponse> me(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String auth
    ) {
        JwtClaims c = service.obtenerUsuarioAutenticado(extraerBearer(auth));
        return ResponseEntity.ok(new MeHttpResponse(
                true,
                c.estudianteId(),
                c.codigoUniversitario(),
                c.rol(),
                c.tokenId(),
                c.expiresAtEpochSeconds()
        ));
    }

    @PostMapping("/logout")
    public ResponseEntity<LogoutHttpResponse> logout(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String auth,
            @RequestBody(required = false) LogoutHttpRequest req
    ) {
        UUID sessionId = req != null ? req.getSessionId() : null;
        service.cerrarSesion(extraerBearer(auth), sessionId);
        return ResponseEntity.ok(new LogoutHttpResponse("Sesión cerrada correctamente.", false));
    }

    private String extraerBearer(String header) {
        if (header == null || !header.startsWith(BEARER_PREFIX)) {
            return null;
        }
        return header.substring(BEARER_PREFIX.length()).trim();
    }
}
