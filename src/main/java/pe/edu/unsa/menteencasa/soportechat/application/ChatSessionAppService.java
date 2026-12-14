package pe.edu.unsa.menteencasa.soportechat.application;

import pe.edu.unsa.menteencasa.soportechat.domain.ChatSession;

import java.util.List;
import java.util.UUID;

public interface ChatSessionAppService {

    UUID startChat(StartChatRequest request);

    void sendMessage(SendMessageRequest request);

    void closeChat(UUID chatId);

    ChatSession getChat(UUID chatId);

    List<ChatSession> getActiveChatsByPsychologist(UUID psychologistId);
}
