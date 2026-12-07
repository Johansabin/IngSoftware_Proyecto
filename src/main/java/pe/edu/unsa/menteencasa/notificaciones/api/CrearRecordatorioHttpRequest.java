package pe.edu.unsa.menteencasa.notificaciones.api;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Payload HTTP para crear un recordatorio.
 */
public class CrearRecordatorioHttpRequest {

    private UUID estudianteId;
    private String mensaje;
    private LocalDateTime fechaProgramada;

    public UUID getEstudianteId() {
        return estudianteId;
    }

    public void setEstudianteId(UUID estudianteId) {
        this.estudianteId = estudianteId;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

    public LocalDateTime getFechaProgramada() {
        return fechaProgramada;
    }

    public void setFechaProgramada(LocalDateTime fechaProgramada) {
        this.fechaProgramada = fechaProgramada;
    }
}
