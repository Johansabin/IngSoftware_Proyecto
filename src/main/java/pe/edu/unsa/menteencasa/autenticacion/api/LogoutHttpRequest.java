package pe.edu.unsa.menteencasa.autenticacion.api;

import java.util.UUID;

public class LogoutHttpRequest {
    private UUID sessionId;
    private String codigoUniversitario;

    public LogoutHttpRequest() {}
    public LogoutHttpRequest(UUID sessionId, String codigoUniversitario) {
        this.sessionId = sessionId;
        this.codigoUniversitario = codigoUniversitario;
    }
    public UUID getSessionId() { return sessionId; }
    public void setSessionId(UUID sessionId) { this.sessionId = sessionId; }
    public String getCodigoUniversitario() { return codigoUniversitario; }
    public void setCodigoUniversitario(String codigoUniversitario) { this.codigoUniversitario = codigoUniversitario; }
}
