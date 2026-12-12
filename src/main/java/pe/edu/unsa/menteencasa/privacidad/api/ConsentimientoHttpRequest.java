package pe.edu.unsa.menteencasa.privacidad.api;

import java.util.UUID;

public class ConsentimientoHttpRequest {

    private UUID estudianteId;
    private Boolean aceptado;

    public UUID getEstudianteId() { return estudianteId; }
    public void setEstudianteId(UUID estudianteId) { this.estudianteId = estudianteId; }

    public Boolean getAceptado() { return aceptado; }
    public void setAceptado(Boolean aceptado) { this.aceptado = aceptado; }
}