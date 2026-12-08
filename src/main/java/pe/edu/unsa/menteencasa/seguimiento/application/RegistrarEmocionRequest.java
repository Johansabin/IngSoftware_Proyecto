package pe.edu.unsa.menteencasa.seguimiento.application;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/**
 * DTO de comando para registrar una emocion en la bitacora de un estudiante
 * sin acoplar a los clientes externos con la construccion directa del dominio.
 */
public final class RegistrarEmocionRequest {

    private final UUID estudianteId;
    private final LocalDate fecha;
    private final String tipo;
    private final int valorEscala;
    private final String descripcion;

    public RegistrarEmocionRequest(
            UUID estudianteId,
            LocalDate fecha,
            String tipo,
            int valorEscala,
            String descripcion) {
        this.estudianteId = Objects.requireNonNull(estudianteId, "El id del estudiante es obligatorio");
        this.fecha = Objects.requireNonNull(fecha, "La fecha es obligatoria");
        this.tipo = Objects.requireNonNull(tipo, "El tipo de emocion es obligatorio");
        this.valorEscala = valorEscala;
        this.descripcion = descripcion;
    }

    public UUID getEstudianteId() {
        return estudianteId;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public String getTipo() {
        return tipo;
    }

    public int getValorEscala() {
        return valorEscala;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
