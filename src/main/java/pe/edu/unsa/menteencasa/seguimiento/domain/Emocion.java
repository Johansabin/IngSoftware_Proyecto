package pe.edu.unsa.menteencasa.seguimiento.domain;

import java.time.LocalDate;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

/**
 * Registro individual de una emocion reportada por un estudiante en una fecha.
 *
 * <p>Encapsula sus datos inmutables, normaliza el tipo de emocion y expone
 * comportamiento propio ({@link #indicaEstres()}, {@link #getValorEscala()}).</p>
 */
public class Emocion {

    private final UUID id;
    private final LocalDate fecha;
    private final String tipo;
    private final EscalaEmocional escala;
    private final String descripcion;

    public Emocion(LocalDate fecha, String tipo, EscalaEmocional escala, String descripcion) {
        this.fecha = Objects.requireNonNull(fecha, "La fecha es obligatoria");
        Objects.requireNonNull(tipo, "El tipo de emocion es obligatorio");
        if (tipo.isBlank()) {
            throw new IllegalArgumentException("El tipo de emocion no puede estar vacio");
        }
        this.tipo = tipo.trim().toLowerCase(Locale.ROOT);
        this.escala = Objects.requireNonNull(escala, "La escala emocional es obligatoria");
        this.descripcion = descripcion;
        this.id = UUID.randomUUID();
    }

    public UUID getId() {
        return id;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public String getTipo() {
        return tipo;
    }

    public EscalaEmocional getEscala() {
        return escala;
    }

    public String getDescripcion() {
        return descripcion;
    }

    /**
     * Una emocion se considera indicadora de estres cuando su escala es alta.
     */
    public boolean indicaEstres() {
        return escala.esAlta();
    }

    /**
     * Valor numerico de la escala emocional de este registro.
     */
    public int getValorEscala() {
        return escala.getValor();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Emocion that)) {
            return false;
        }
        return id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Emocion{id=" + id + ", fecha=" + fecha + ", tipo='" + tipo + "', escala=" + escala + "}";
    }
}
