package pe.edu.unsa.menteencasa.soportechat.api;

import java.util.UUID;

public class StartChatHttpRequest {

    private UUID psychologistId;

    public UUID getPsychologistId() {
        return psychologistId;
    }

    public void setPsychologistId(UUID psychologistId) {
        this.psychologistId = psychologistId;
    }
}
