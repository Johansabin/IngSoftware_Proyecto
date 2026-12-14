package pe.edu.unsa.menteencasa.seguimiento.application;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/**
 * DTO de comando para registrar una emocion en la bitacora de un estudiante
 * sin acoplar a los clientes externos con la construccion directa del dominio.
 */
public record RegistrarEmocionRequest(
        UUID estudianteId,
        LocalDate fecha,
        String tipo,
        int valorEscala,
        String descripcion) {

    public RegistrarEmocionRequest {
        Objects.requireNonNull(estudianteId, "El id del estudiante es obligatorio");
        Objects.requireNonNull(fecha, "La fecha es obligatoria");
        Objects.requireNonNull(tipo, "El tipo de emocion es obligatorio");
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
