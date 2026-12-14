package pe.edu.unsa.menteencasa.autenticacion.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.filter.OncePerRequestFilter;
import pe.edu.unsa.menteencasa.autenticacion.application.JwtClaims;
import pe.edu.unsa.menteencasa.autenticacion.application.JwtTokenPort;
import pe.edu.unsa.menteencasa.comun.AutorizacionRequestHelper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.Optional;

public class JwtAuthenticationFilter extends OncePerRequestFilter {
    public static final String ATTR_JWT_CLAIMS = AutorizacionRequestHelper.ATTR_JWT_CLAIMS;
    public static final String ATTR_ESTUDIANTE_ID = AutorizacionRequestHelper.ATTR_ESTUDIANTE_ID;
    public static final String ATTR_ROL = AutorizacionRequestHelper.ATTR_ROL;
    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtTokenPort jwtTokenPort;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public JwtAuthenticationFilter(JwtTokenPort jwtTokenPort) {
        this.jwtTokenPort = Objects.requireNonNull(jwtTokenPort, "jwtTokenPort es obligatorio");
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        if (HttpMethod.OPTIONS.matches(request.getMethod())) {
            return true;
        }
        String path = request.getRequestURI();
        if (path == null || !path.startsWith("/api/v1/")) {
            return true;
        }
        return "/api/v1/auth/login".equals(path) || "/api/v1/auth/register".equals(path);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith(BEARER_PREFIX)) {
            escribir401(response, "Token JWT ausente. Incluye Authorization: Bearer <token>.");
            return;
        }
        Optional<JwtClaims> claimsOpt = jwtTokenPort.validarToken(authHeader.substring(BEARER_PREFIX.length()).trim());
        if (claimsOpt.isEmpty()) {
            escribir401(response, "Token JWT inválido, expirado o revocado.");
            return;
        }
        JwtClaims claims = claimsOpt.get();
        request.setAttribute(AutorizacionRequestHelper.ATTR_JWT_CLAIMS, claims);
        request.setAttribute(AutorizacionRequestHelper.ATTR_ESTUDIANTE_ID, claims.estudianteId());
        request.setAttribute(AutorizacionRequestHelper.ATTR_ROL, claims.rol());
        chain.doFilter(request, response);
    }

    private void escribir401(HttpServletResponse response, String detalle) throws IOException {
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(objectMapper.writeValueAsString(AuthErrorResponse.of("NO_AUTORIZADO", detalle)));
    }
}
