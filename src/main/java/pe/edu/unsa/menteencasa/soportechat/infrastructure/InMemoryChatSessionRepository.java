package pe.edu.unsa.menteencasa.soportechat.infrastructure;

import pe.edu.unsa.menteencasa.soportechat.domain.ChatSession;
import pe.edu.unsa.menteencasa.soportechat.domain.ChatSessionRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class InMemoryChatSessionRepository implements ChatSessionRepository {

    private final ConcurrentMap<UUID, ChatSession> sessions = new ConcurrentHashMap<>();

    @Override
    public void save(ChatSession chatSession) {
        Objects.requireNonNull(chatSession, "La sesion de chat es obligatoria");
        sessions.put(chatSession.getId(), chatSession);
    }

    @Override
    public Optional<ChatSession> findById(UUID id) {
        Objects.requireNonNull(id, "El id del chat es obligatorio");
        return Optional.ofNullable(sessions.get(id));
    }

    @Override
    public List<ChatSession> findActiveByPsychologist(UUID psychologistId) {
        Objects.requireNonNull(psychologistId, "El id del psicologo es obligatorio");

        List<ChatSession> activeSessions = new ArrayList<>();
        for (ChatSession session : sessions.values()) {
            if (session.isActive() && session.isAssignedTo(psychologistId)) {
                activeSessions.add(session);
            }
        }

        return activeSessions;
    }
}
