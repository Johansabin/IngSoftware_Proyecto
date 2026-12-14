package pe.edu.unsa.menteencasa.soportechat.application;

import pe.edu.unsa.menteencasa.autenticacion.application.UsuarioConsultaApi;
import pe.edu.unsa.menteencasa.autenticacion.application.UsuarioResumenDto;
import pe.edu.unsa.menteencasa.soportechat.domain.ChatSession;
import pe.edu.unsa.menteencasa.soportechat.domain.ChatSessionFactory;
import pe.edu.unsa.menteencasa.soportechat.domain.ChatSessionRepository;
import pe.edu.unsa.menteencasa.soportechat.domain.Message;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class ChatSessionAppServiceImpl implements ChatSessionAppService {

    private static final String ROL_PSICOLOGO = "PSICOLOGO";

    private final ChatSessionRepository chatSessionRepository;
    private final UsuarioConsultaApi usuarioConsultaApi;

    public ChatSessionAppServiceImpl(
            ChatSessionRepository chatSessionRepository,
            UsuarioConsultaApi usuarioConsultaApi) {
        this.chatSessionRepository = Objects.requireNonNull(chatSessionRepository, "El repositorio de chat es obligatorio");
        this.usuarioConsultaApi = Objects.requireNonNull(usuarioConsultaApi, "La consulta de usuarios es obligatoria");
    }

    @Override
    public UUID startChat(StartChatRequest request) {
        Objects.requireNonNull(request, "La solicitud de inicio de chat es obligatoria");

        validarPsicologo(request.getPsychologistId());

        ChatSession chatSession = createChatSession(request);
        saveChatSession(chatSession);
        return chatSession.getId();
    }

    @Override
    public void sendMessage(SendMessageRequest request) {
        Objects.requireNonNull(request, "La solicitud de envio de mensaje es obligatoria");

        ChatSession chatSession = getChat(request.getChatId());
        chatSession.sendMessage(createMessage(request));
        saveChatSession(chatSession);
    }

    @Override
    public void closeChat(UUID chatId) {
        ChatSession chatSession = getChat(chatId);
        chatSession.close();
        saveChatSession(chatSession);
    }

    @Override
    public ChatSession getChat(UUID chatId) {
        Objects.requireNonNull(chatId, "El id del chat es obligatorio");

        return chatSessionRepository.findById(chatId)
                .orElseThrow(() -> new ChatSessionNotFoundException(chatId));
    }

    @Override
    public List<ChatSession> getActiveChatsByPsychologist(UUID psychologistId) {
        Objects.requireNonNull(psychologistId, "El id del psicologo es obligatorio");
        return chatSessionRepository.findActiveByPsychologist(psychologistId);
    }

    private void validarPsicologo(UUID psychologistId) {
        UsuarioResumenDto usuario = usuarioConsultaApi.buscarResumenPorId(psychologistId)
                .orElseThrow(() -> new PsicologoNoEncontradoException(psychologistId));
        if (!usuario.activo()) {
            throw new IllegalArgumentException(
                    "El psicologo indicado no se encuentra activo: " + psychologistId);
        }
        if (usuario.rol() == null || !ROL_PSICOLOGO.equalsIgnoreCase(usuario.rol())) {
            throw new IllegalArgumentException(
                    "El usuario indicado no tiene rol PSICOLOGO: " + psychologistId);
        }
    }

    private ChatSession createChatSession(StartChatRequest request) {
        return ChatSessionFactory.start(request.getPsychologistId());
    }

    private Message createMessage(SendMessageRequest request) {
        return new Message(request.getContent(), request.getSenderRole());
    }

    private void saveChatSession(ChatSession chatSession) {
        chatSessionRepository.save(chatSession);
    }
}
