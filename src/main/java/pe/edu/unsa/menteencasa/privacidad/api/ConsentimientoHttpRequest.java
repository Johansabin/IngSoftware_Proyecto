package pe.edu.unsa.menteencasa.privacidad.api;

import java.util.UUID;

public class ConsentimientoHttpRequest {

    private UUID estudianteId;
    private boolean aceptado;

    public UUID getEstudianteId() { return estudianteId; }
    public void setEstudianteId(UUID estudianteId) { this.estudianteId = estudianteId; }

    public boolean isAceptado() { return aceptado; }
    public void setAceptado(boolean aceptado) { this.aceptado = aceptado; }
}