package pe.edu.unsa.menteencasa.soportechat.presentation;

import pe.edu.unsa.menteencasa.soportechat.application.ChatSessionAppService;
import pe.edu.unsa.menteencasa.soportechat.application.SendMessageRequest;
import pe.edu.unsa.menteencasa.soportechat.application.StartChatRequest;
import pe.edu.unsa.menteencasa.soportechat.domain.ChatSession;
import pe.edu.unsa.menteencasa.soportechat.domain.SenderRole;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class SupportChatDemoRunner implements CommandLineRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(SupportChatDemoRunner.class);

    private final ChatSessionAppService chatSessionAppService;

    public SupportChatDemoRunner(ChatSessionAppService chatSessionAppService) {
        this.chatSessionAppService = chatSessionAppService;
    }

    @Override
    public void run(String... args) {
        UUID psychologistId = UUID.fromString("11111111-1111-1111-1111-111111111111");
        UUID chatId = chatSessionAppService.startChat(new StartChatRequest(psychologistId));

        chatSessionAppService.sendMessage(new SendMessageRequest(
                chatId,
                "Necesito hablar con alguien sobre mi estres academico.",
                SenderRole.STUDENT));

        ChatSession chatSession = chatSessionAppService.getChat(chatId);
        LOGGER.info("BC3 Support Chat running");
        LOGGER.info("Demo chat id: {}", chatSession.getId());
        LOGGER.info("Demo psychologist id: {}", chatSession.getPsychologistId());
        LOGGER.info("Demo messages: {}", chatSession.getMessages().size());
    }
}
