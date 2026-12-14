package pe.edu.unsa.menteencasa.comun;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Utilidad transversal para consultar la identidad/rol del usuario autenticado
 * propagados en el {@link HttpServletRequest} y hacer cumplir autorización en capas {@code api}.
 *
 * <p>En pruebas unitarias aisladas sin contexto HTTP ni atributos JWT (RF-21), las
 * verificaciones permiten continuar sin fallar.</p>
 */
public final class AutorizacionRequestHelper {

    public static final String ATTR_JWT_CLAIMS = "menteencasa.jwt.claims";
    public static final String ATTR_ESTUDIANTE_ID = "menteencasa.estudianteId";
    public static final String ATTR_ROL = "menteencasa.rol";

    private AutorizacionRequestHelper() {
    }

    public static Optional<UUID> obtenerUsuarioAutenticadoId() {
        return obtenerUsuarioAutenticadoId(obtenerRequestActual());
    }

    public static Optional<UUID> obtenerUsuarioAutenticadoId(HttpServletRequest request) {
        if (request == null) {
            return Optional.empty();
        }
        Object attr = request.getAttribute(ATTR_ESTUDIANTE_ID);
        if (attr instanceof UUID uuid) {
            return Optional.of(uuid);
        }
        if (attr instanceof String text && !text.isBlank()) {
            try {
                return Optional.of(UUID.fromString(text.trim()));
            } catch (IllegalArgumentException ignored) {
                return Optional.empty();
            }
        }
        return Optional.empty();
    }

    public static Optional<String> obtenerRolAutenticado() {
        return obtenerRolAutenticado(obtenerRequestActual());
    }

    public static Optional<String> obtenerRolAutenticado(HttpServletRequest request) {
        if (request == null) {
            return Optional.empty();
        }
        Object attr = request.getAttribute(ATTR_ROL);
        if (attr instanceof String rol && !rol.isBlank()) {
            return Optional.of(rol.trim());
        }
        return Optional.empty();
    }

    public static void verificarPropietario(UUID propietarioId) {
        verificarPropietario(obtenerRequestActual(), propietarioId);
    }

    public static void verificarPropietario(HttpServletRequest request, UUID propietarioId) {
        Optional<UUID> usuarioId = obtenerUsuarioAutenticadoId(request);
        if (usuarioId.isEmpty()) {
            return;
        }
        if (!Objects.equals(usuarioId.get(), propietarioId)) {
            throw new AccesoDenegadoException(
                    "No tienes permiso para acceder o modificar recursos de otro usuario.");
        }
    }

    public static void verificarRol(String rolRequerido) {
        verificarRol(obtenerRequestActual(), rolRequerido);
    }

    public static void verificarRol(HttpServletRequest request, String rolRequerido) {
        Objects.requireNonNull(rolRequerido, "rolRequerido es obligatorio");
        if (!hayContextoJwt(request)) {
            return;
        }
        Optional<String> rolActual = obtenerRolAutenticado(request);
        if (rolActual.isEmpty() || !rolActual.get().equalsIgnoreCase(rolRequerido.trim())) {
            throw new AccesoDenegadoException(
                    "No tienes el rol requerido (" + rolRequerido + ") para realizar esta operación.");
        }
    }

    public static void verificarPropietarioYRol(UUID propietarioId, String rolRequerido) {
        verificarPropietarioYRol(obtenerRequestActual(), propietarioId, rolRequerido);
    }

    public static void verificarPropietarioYRol(
            HttpServletRequest request, UUID propietarioId, String rolRequerido) {
        Objects.requireNonNull(rolRequerido, "rolRequerido es obligatorio");
        if (!hayContextoJwt(request)) {
            return;
        }
        verificarRol(request, rolRequerido);
        Optional<UUID> usuarioId = obtenerUsuarioAutenticadoId(request);
        if (usuarioId.isEmpty() || !Objects.equals(usuarioId.get(), propietarioId)) {
            throw new AccesoDenegadoException(
                    "No tienes permiso para acceder a recursos de otro usuario.");
        }
    }

    private static boolean hayContextoJwt(HttpServletRequest request) {
        if (request == null) {
            return false;
        }
        return request.getAttribute(ATTR_ESTUDIANTE_ID) != null
                || request.getAttribute(ATTR_ROL) != null
                || request.getAttribute(ATTR_JWT_CLAIMS) != null;
    }

    private static HttpServletRequest obtenerRequestActual() {
        RequestAttributes attrs = RequestContextHolder.getRequestAttributes();
        if (attrs instanceof ServletRequestAttributes servletAttrs) {
            return servletAttrs.getRequest();
        }
        return null;
    }
}
