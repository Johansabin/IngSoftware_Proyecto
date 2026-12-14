package pe.edu.unsa.menteencasa.soportechat.api;

import pe.edu.unsa.menteencasa.comun.AutorizacionRequestHelper;
import pe.edu.unsa.menteencasa.soportechat.application.ChatSessionAppService;
import pe.edu.unsa.menteencasa.soportechat.application.SendMessageRequest;
import pe.edu.unsa.menteencasa.soportechat.application.StartChatRequest;
import pe.edu.unsa.menteencasa.soportechat.domain.SenderRole;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * API REST del módulo BC3 Soporte Chat Anónimo.
 */
@RestController
@RequestMapping("/api/v1/support-chats")
public class SupportChatController {

    private static final String ROL_PSICOLOGO = "PSICOLOGO";

    private final ChatSessionAppService chatSessionAppService;

    public SupportChatController(ChatSessionAppService chatSessionAppService) {
        this.chatSessionAppService = chatSessionAppService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ChatSessionResponse startChat(@RequestBody StartChatHttpRequest request) {
        UUID chatId = chatSessionAppService.startChat(new StartChatRequest(request.getPsychologistId()));
        return getChat(chatId);
    }

    @PostMapping("/{chatId}/messages")
    public ChatSessionResponse sendMessage(
            @PathVariable UUID chatId,
            @RequestBody SendMessageHttpRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("El cuerpo de la solicitud es obligatorio");
        }
        if (request.getSenderRole() == SenderRole.PSYCHOLOGIST) {
            AutorizacionRequestHelper.verificarRol(ROL_PSICOLOGO);
        }
        chatSessionAppService.sendMessage(new SendMessageRequest(
                chatId,
                request.getContent(),
                request.getSenderRole()));
        return getChat(chatId);
    }

    @PostMapping("/{chatId}/close")
    public ChatSessionResponse closeChat(@PathVariable UUID chatId) {
        chatSessionAppService.closeChat(chatId);
        return getChat(chatId);
    }

    @GetMapping("/{chatId}")
    public ChatSessionResponse getChat(@PathVariable UUID chatId) {
        return new ChatSessionResponse(chatSessionAppService.getChat(chatId));
    }

    @GetMapping("/psychologists/{psychologistId}/active")
    public List<ChatSessionResponse> getActiveChatsByPsychologist(@PathVariable UUID psychologistId) {
        AutorizacionRequestHelper.verificarPropietarioYRol(psychologistId, ROL_PSICOLOGO);
        return chatSessionAppService.getActiveChatsByPsychologist(psychologistId).stream()
                .map(ChatSessionResponse::new)
                .toList();
    }
}
