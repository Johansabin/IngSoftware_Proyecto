package pe.edu.unsa.menteencasa.autenticacion.domain;

import pe.edu.unsa.menteencasa.comun.DatosAuditoria;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Objects;
import java.util.UUID;

public class Sesion {
    private final UUID id;
    private final UUID estudianteId;
    private final String codigoUsuario;
    private final String ipOrigen;
    private DatosAuditoria auditoria;
    private final LocalDateTime fechaInicio;
    private LocalDateTime fechaFin;
    private boolean activa;

    public Sesion(String codigoUsuario) {
        this(codigoUsuario, "127.0.0.1", Clock.system(ZoneOffset.UTC));
    }

    public Sesion(String codigoUsuario, String ipOrigen) {
        this(codigoUsuario, ipOrigen, Clock.system(ZoneOffset.UTC));
    }

    public Sesion(String codigoUsuario, String ipOrigen, Clock clock) {
        this(resolverEstudianteIdSeguro(codigoUsuario), codigoUsuario, ipOrigen, clock);
    }

    public Sesion(UUID estudianteId, String codigoUsuario, String ipOrigen) {
        this(estudianteId, codigoUsuario, ipOrigen, Clock.system(ZoneOffset.UTC));
    }

    public Sesion(UUID estudianteId, String codigoUsuario, String ipOrigen, Clock clock) {
        this.estudianteId = Objects.requireNonNull(estudianteId, "El ID del usuario es obligatorio.");
        if (codigoUsuario == null || codigoUsuario.isBlank()) {
            throw new IllegalArgumentException("El código de usuario no puede ser nulo o vacío.");
        }
        if (ipOrigen == null || ipOrigen.isBlank()) {
            throw new IllegalArgumentException("La dirección IP de origen no puede ser nula o vacía.");
        }
        Objects.requireNonNull(clock, "El reloj no puede ser nulo.");
        this.id = UUID.randomUUID();
        this.codigoUsuario = codigoUsuario.trim();
        this.ipOrigen = ipOrigen.trim();
        this.auditoria = new DatosAuditoria(clock);
        this.fechaInicio = this.auditoria.getCreadoEn();
        this.activa = true;
    }

    private static UUID resolverEstudianteIdSeguro(String codigoUsuario) {
        if (codigoUsuario == null || codigoUsuario.isBlank()) {
            throw new IllegalArgumentException("El código de usuario no puede ser nulo o vacío.");
        }
        return generarEstudianteIdDeterministico(codigoUsuario.trim());
    }

    public static UUID generarEstudianteIdDeterministico(String codigoUsuario) {
        Objects.requireNonNull(codigoUsuario, "El código de usuario no puede ser nulo.");
        return UUID.nameUUIDFromBytes(("menteencasa:estudiante:" + codigoUsuario.trim()).getBytes(StandardCharsets.UTF_8));
    }

    public void desactivar() { desactivar(Clock.system(ZoneOffset.UTC)); }

    public void desactivar(Clock clock) {
        if (this.activa) {
            this.activa = false;
            this.auditoria = this.auditoria.actualizar(clock);
            this.fechaFin = this.auditoria.getActualizadoEn();
        }
    }

    public UUID getId() { return id; }
    public UUID getEstudianteId() { return estudianteId; }
    public String getCodigoUsuario() { return codigoUsuario; }
    public String getIpOrigen() { return ipOrigen; }
    public DatosAuditoria getAuditoria() { return auditoria; }
    public LocalDateTime getFechaInicio() { return fechaInicio; }
    public LocalDateTime getFechaFin() { return fechaFin; }
    public boolean isActiva() { return activa; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Sesion sesion)) return false;
        return id.equals(sesion.id);
    }

    @Override
    public int hashCode() { return id.hashCode(); }
}
