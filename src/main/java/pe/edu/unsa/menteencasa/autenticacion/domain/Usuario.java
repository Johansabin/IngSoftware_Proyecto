package pe.edu.unsa.menteencasa.autenticacion.domain;

import pe.edu.unsa.menteencasa.comun.DatosAuditoria;

import java.time.Clock;
import java.time.ZoneOffset;
import java.util.Objects;
import java.util.UUID;

/**
 * Entidad raíz de usuario autenticable dentro del contexto de Autenticación.
 */
public class Usuario {

    private final UUID id;
    private final String codigoUniversitario;
    private final String nombreCompleto;
    private final String hashContrasena;
    private final RolUsuario rol;
    private boolean activo;
    private DatosAuditoria auditoria;

    public Usuario(
            String codigoUniversitario,
            String nombreCompleto,
            String hashContrasena,
            RolUsuario rol
    ) {
        this(UUID.randomUUID(), codigoUniversitario, nombreCompleto, hashContrasena, rol, true,
                Clock.system(ZoneOffset.UTC));
    }

    public Usuario(
            UUID id,
            String codigoUniversitario,
            String nombreCompleto,
            String hashContrasena,
            RolUsuario rol,
            boolean activo
    ) {
        this(id, codigoUniversitario, nombreCompleto, hashContrasena, rol, activo, Clock.system(ZoneOffset.UTC));
    }

    public Usuario(
            UUID id,
            String codigoUniversitario,
            String nombreCompleto,
            String hashContrasena,
            RolUsuario rol,
            boolean activo,
            Clock clock
    ) {
        this.id = Objects.requireNonNull(id, "El identificador del usuario es obligatorio.");
        if (codigoUniversitario == null || codigoUniversitario.isBlank()) {
            throw new IllegalArgumentException("El código universitario es obligatorio.");
        }
        String codigoLimpio = codigoUniversitario.trim();
        if (!codigoLimpio.matches("^\\d{8}$")) {
            throw new IllegalArgumentException("El código universitario debe tener exactamente 8 dígitos numéricos.");
        }
        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            throw new IllegalArgumentException("El nombre completo es obligatorio.");
        }
        if (hashContrasena == null || hashContrasena.isBlank()) {
            throw new IllegalArgumentException("El hash de contraseña es obligatorio.");
        }
        this.codigoUniversitario = codigoLimpio;
        this.nombreCompleto = nombreCompleto.trim();
        this.hashContrasena = hashContrasena;
        this.rol = Objects.requireNonNull(rol, "El rol de usuario es obligatorio.");
        this.activo = activo;
        this.auditoria = new DatosAuditoria(Objects.requireNonNull(clock, "El reloj no puede ser nulo."));
    }

    public void desactivar() {
        desactivar(Clock.system(ZoneOffset.UTC));
    }

    public void desactivar(Clock clock) {
        if (this.activo) {
            this.activo = false;
            this.auditoria = this.auditoria.actualizar(clock);
        }
    }

    public void activar() {
        activar(Clock.system(ZoneOffset.UTC));
    }

    public void activar(Clock clock) {
        if (!this.activo) {
            this.activo = true;
            this.auditoria = this.auditoria.actualizar(clock);
        }
    }

    public UUID getId() {
        return id;
    }

    public String getCodigoUniversitario() {
        return codigoUniversitario;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public String getHashContrasena() {
        return hashContrasena;
    }

    public RolUsuario getRol() {
        return rol;
    }

    public boolean isActivo() {
        return activo;
    }

    public DatosAuditoria getAuditoria() {
        return auditoria;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Usuario usuario)) {
            return false;
        }
        return id.equals(usuario.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return "Usuario{"
                + "id=" + id
                + ", codigoUniversitario='" + codigoUniversitario + '\''
                + ", nombreCompleto='" + nombreCompleto + '\''
                + ", rol=" + rol
                + ", activo=" + activo
                + '}';
    }
}
