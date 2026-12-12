package pe.edu.unsa.menteencasa.comun;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Objects;

/**
 * Value Object compartido e inmutable para auditoría de entidades de dominio.
 * Centraliza las marcas temporales de creación y última actualización para todos los módulos.
 */
public final class DatosAuditoria {

    private final LocalDateTime creadoEn;
    private final LocalDateTime actualizadoEn;

    public DatosAuditoria() {
        this(Clock.system(ZoneOffset.UTC));
    }

    public DatosAuditoria(Clock clock) {
        Objects.requireNonNull(clock, "El reloj no puede ser nulo");
        LocalDateTime ahora = LocalDateTime.now(clock);
        this.creadoEn = ahora;
        this.actualizadoEn = ahora;
    }

    public DatosAuditoria(LocalDateTime creadoEn, LocalDateTime actualizadoEn) {
        this.creadoEn = Objects.requireNonNull(creadoEn, "La fecha de creación no puede ser nula");
        this.actualizadoEn = Objects.requireNonNull(actualizadoEn, "La fecha de actualización no puede ser nula");
    }

    /**
     * Retorna una nueva instancia con la fecha de actualización renovada en UTC.
     */
    public DatosAuditoria actualizar() {
        return actualizar(Clock.system(ZoneOffset.UTC));
    }

    /**
     * Retorna una nueva instancia con la fecha de actualización renovada usando el reloj indicado.
     */
    public DatosAuditoria actualizar(Clock clock) {
        Objects.requireNonNull(clock, "El reloj no puede ser nulo");
        return new DatosAuditoria(this.creadoEn, LocalDateTime.now(clock));
    }

    public LocalDateTime getCreadoEn() {
        return creadoEn;
    }

    public LocalDateTime getActualizadoEn() {
        return actualizadoEn;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DatosAuditoria that)) {
            return false;
        }
        return creadoEn.equals(that.creadoEn) && actualizadoEn.equals(that.actualizadoEn);
    }

    @Override
    public int hashCode() {
        return Objects.hash(creadoEn, actualizadoEn);
    }

    @Override
    public String toString() {
        return "DatosAuditoria{creadoEn=" + creadoEn + ", actualizadoEn=" + actualizadoEn + '}';
    }
}
