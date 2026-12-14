package pe.edu.unsa.menteencasa.soportechat.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pe.edu.unsa.menteencasa.autenticacion.application.UsuarioConsultaApi;
import pe.edu.unsa.menteencasa.autenticacion.application.UsuarioResumenDto;
import pe.edu.unsa.menteencasa.soportechat.domain.ChatSession;
import pe.edu.unsa.menteencasa.soportechat.domain.SenderRole;
import pe.edu.unsa.menteencasa.soportechat.infrastructure.InMemoryChatSessionRepository;

class ChatSessionAppServiceImplTest {

    private InMemoryChatSessionRepository repository;
    private Map<UUID, UsuarioResumenDto> usuariosStub;
    private UsuarioConsultaApi usuarioConsultaApi;
    private ChatSessionAppServiceImpl service;

    @BeforeEach
    void setUp() {
        repository = new InMemoryChatSessionRepository();
        usuariosStub = new HashMap<>();
        usuarioConsultaApi = id -> Optional.ofNullable(usuariosStub.get(id));
        service = new ChatSessionAppServiceImpl(repository, usuarioConsultaApi);
    }

    private void registrarUsuario(UUID id, String rol, boolean activo) {
        usuariosStub.put(id, new UsuarioResumenDto(id, "10000001", "Usuario Prueba", rol, activo));
    }

    @Test
    void flujoCompletoDeChatYListadoActivosPorPsicologo() {
        // Arrange
        UUID psicologoId = UUID.randomUUID();
        UUID otroPsicologoId = UUID.randomUUID();
        registrarUsuario(psicologoId, "PSICOLOGO", true);
        registrarUsuario(otroPsicologoId, "PSICOLOGO", true);
        StartChatRequest inicioReq = new StartChatRequest(psicologoId);

        // Act
        UUID chatId1 = service.startChat(inicioReq);
        UUID chatId2 = service.startChat(new StartChatRequest(psicologoId));
        service.startChat(new StartChatRequest(otroPsicologoId));

        SendMessageRequest msgReq = new SendMessageRequest(chatId1, "Hola, necesito ayuda", SenderRole.STUDENT);
        service.sendMessage(msgReq);
        service.closeChat(chatId2);

        ChatSession sesion1 = service.getChat(chatId1);
        List<ChatSession> activos = service.getActiveChatsByPsychologist(psicologoId);

        // Assert
        assertNotNull(sesion1);
        assertEquals(1, sesion1.getMessages().size());
        assertEquals("Hola, necesito ayuda", sesion1.getMessages().get(0).getContent());
        assertEquals(1, activos.size());
        assertEquals(chatId1, activos.get(0).getId());
        assertFalse(service.getChat(chatId2).isActive());
    }

    @Test
    void startChat_psicologoInexistente_lanzaPsicologoNoEncontradoException() {
        UUID psicologoInexistente = UUID.randomUUID();
        StartChatRequest req = new StartChatRequest(psicologoInexistente);

        PsicologoNoEncontradoException ex = assertThrows(
                PsicologoNoEncontradoException.class,
                () -> service.startChat(req));
        assertTrue(ex.getMessage().contains(psicologoInexistente.toString()));
        assertTrue(repository.findActiveByPsychologist(psicologoInexistente).isEmpty());
    }

    @Test
    void startChat_usuarioConRolEstudiante_lanzaIllegalArgumentException() {
        UUID estudianteId = UUID.randomUUID();
        registrarUsuario(estudianteId, "ESTUDIANTE", true);
        StartChatRequest req = new StartChatRequest(estudianteId);

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> service.startChat(req));
        assertTrue(ex.getMessage().contains("PSICOLOGO"));
        assertTrue(repository.findActiveByPsychologist(estudianteId).isEmpty());
    }

    @Test
    void startChat_psicologoInactivo_lanzaIllegalArgumentException() {
        UUID psicologoInactivoId = UUID.randomUUID();
        registrarUsuario(psicologoInactivoId, "PSICOLOGO", false);
        StartChatRequest req = new StartChatRequest(psicologoInactivoId);

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> service.startChat(req));
        assertTrue(ex.getMessage().contains("activo"));
        assertTrue(repository.findActiveByPsychologist(psicologoInactivoId).isEmpty());
    }

    @Test
    void getChatInexistente_lanzaChatSessionNotFoundException() {
        // Arrange
        UUID inexistente = UUID.randomUUID();

        // Act & Assert
        ChatSessionNotFoundException ex = assertThrows(
                ChatSessionNotFoundException.class,
                () -> service.getChat(inexistente));
        assertTrue(ex.getMessage().contains(inexistente.toString()));
    }

    @Test
    void solicitudesNulas_lanzanNullPointerException() {
        // Act & Assert
        assertThrows(NullPointerException.class, () -> new ChatSessionAppServiceImpl(null, usuarioConsultaApi));
        assertThrows(NullPointerException.class, () -> new ChatSessionAppServiceImpl(repository, null));
        assertThrows(NullPointerException.class, () -> service.startChat(null));
        assertThrows(NullPointerException.class, () -> service.sendMessage(null));
        assertThrows(NullPointerException.class, () -> service.getChat(null));
        assertThrows(NullPointerException.class, () -> service.getActiveChatsByPsychologist(null));
        assertThrows(NullPointerException.class, () -> new StartChatRequest(null));
        assertThrows(NullPointerException.class, () -> new SendMessageRequest(null, "hola", SenderRole.STUDENT));
        assertThrows(NullPointerException.class, () -> repository.save(null));
        assertThrows(NullPointerException.class, () -> repository.findById(null));
        assertThrows(NullPointerException.class, () -> repository.findActiveByPsychologist(null));
    }
}
