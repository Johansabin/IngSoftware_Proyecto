package pe.edu.unsa.menteencasa.soportechat.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import pe.edu.unsa.menteencasa.autenticacion.application.UsuarioConsultaApi;
import pe.edu.unsa.menteencasa.autenticacion.application.UsuarioResumenDto;
import pe.edu.unsa.menteencasa.comun.AutorizacionRequestHelper;
import pe.edu.unsa.menteencasa.soportechat.application.ChatSessionAppService;
import pe.edu.unsa.menteencasa.soportechat.application.StartChatRequest;
import pe.edu.unsa.menteencasa.soportechat.domain.ChatSessionRepository;
import pe.edu.unsa.menteencasa.soportechat.domain.ChatSessionStatus;
import pe.edu.unsa.menteencasa.soportechat.domain.SenderRole;

class SupportChatApiTest {

    private static UsuarioConsultaApi stubConUsuarios(Map<UUID, UsuarioResumenDto> usuarios) {
        return id -> Optional.ofNullable(usuarios.get(id));
    }

    private static void registrarUsuario(
            Map<UUID, UsuarioResumenDto> usuarios,
            UUID id,
            String rol,
            boolean activo) {
        usuarios.put(id, new UsuarioResumenDto(id, "10000001", "Usuario Prueba", rol, activo));
    }

    private static MockMvc crearMockMvc(ChatSessionAppService appService) {
        return MockMvcBuilders
                .standaloneSetup(new SupportChatController(appService))
                .setControllerAdvice(new SupportChatExceptionHandler())
                .build();
    }

    @Test
    void supportChatController_flujoCompletoHttpYDtos() {
        // Arrange
        UUID psicologoId = UUID.randomUUID();
        Map<UUID, UsuarioResumenDto> usuarios = new HashMap<>();
        registrarUsuario(usuarios, psicologoId, "PSICOLOGO", true);

        SupportChatConfiguration config = new SupportChatConfiguration();
        ChatSessionRepository repository = config.chatSessionRepository();
        ChatSessionAppService appService = config.chatSessionAppService(repository, stubConUsuarios(usuarios));
        SupportChatController controller = new SupportChatController(appService);

        StartChatHttpRequest startReq = new StartChatHttpRequest();
        startReq.setPsychologistId(psicologoId);

        // Act: iniciar chat
        ChatSessionResponse creada = controller.startChat(startReq);

        SendMessageHttpRequest msgReq = new SendMessageHttpRequest();
        msgReq.setContent("Mensaje de prueba");
        msgReq.setSenderRole(SenderRole.STUDENT);
        ChatSessionResponse conMensaje = controller.sendMessage(creada.getId(), msgReq);

        List<ChatSessionResponse> activas = controller.getActiveChatsByPsychologist(psicologoId);
        ChatSessionResponse cerrada = controller.closeChat(creada.getId());

        // Assert
        assertNotNull(creada.getId());
        assertTrue(creada.getStudentPseudonym().startsWith("estudiante-"));
        assertEquals(psicologoId, creada.getPsychologistId());
        assertEquals(ChatSessionStatus.ACTIVE, creada.getStatus());

        assertEquals(1, conMensaje.getMessages().size());
        MessageResponse msgResp = conMensaje.getMessages().get(0);
        assertNotNull(msgResp.getId());
        assertEquals("Mensaje de prueba", msgResp.getContent());
        assertEquals(SenderRole.STUDENT, msgResp.getSenderRole());
        assertNotNull(msgResp.getSentAt());

        assertEquals(1, activas.size());
        assertEquals(ChatSessionStatus.CLOSED, cerrada.getStatus());
    }

    @Test
    void supportChatController_mockMvcV1YErroresHttp() throws Exception {
        UUID psicologoId = UUID.randomUUID();
        Map<UUID, UsuarioResumenDto> usuarios = new HashMap<>();
        registrarUsuario(usuarios, psicologoId, "PSICOLOGO", true);

        SupportChatConfiguration config = new SupportChatConfiguration();
        ChatSessionAppService appService = config.chatSessionAppService(
                config.chatSessionRepository(),
                stubConUsuarios(usuarios));
        MockMvc mockMvc = crearMockMvc(appService);

        mockMvc.perform(post("/api/v1/support-chats")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"psychologistId\":\"" + psicologoId + "\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.psychologistId").value(psicologoId.toString()))
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        mockMvc.perform(get("/api/v1/support-chats/00000000-0000-0000-0000-000000000000"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").isNotEmpty());

        mockMvc.perform(post("/api/v1/support-chats")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").isNotEmpty());
    }

    @Test
    void startChat_psicologoInexistenteYRolOInactivo_retornan404Y400() throws Exception {
        UUID estudianteId = UUID.randomUUID();
        UUID psicologoInactivoId = UUID.randomUUID();
        UUID inexistenteId = UUID.randomUUID();
        Map<UUID, UsuarioResumenDto> usuarios = new HashMap<>();
        registrarUsuario(usuarios, estudianteId, "ESTUDIANTE", true);
        registrarUsuario(usuarios, psicologoInactivoId, "PSICOLOGO", false);

        SupportChatConfiguration config = new SupportChatConfiguration();
        ChatSessionAppService appService = config.chatSessionAppService(
                config.chatSessionRepository(),
                stubConUsuarios(usuarios));
        MockMvc mockMvc = crearMockMvc(appService);

        mockMvc.perform(post("/api/v1/support-chats")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"psychologistId\":\"" + inexistenteId + "\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value("NO_ENCONTRADO"))
                .andExpect(jsonPath("$.error").isNotEmpty())
                .andExpect(jsonPath("$.mensaje").isNotEmpty());

        mockMvc.perform(post("/api/v1/support-chats")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"psychologistId\":\"" + estudianteId + "\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("SOLICITUD_INVALIDA"))
                .andExpect(jsonPath("$.error").isNotEmpty());

        mockMvc.perform(post("/api/v1/support-chats")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"psychologistId\":\"" + psicologoInactivoId + "\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("SOLICITUD_INVALIDA"))
                .andExpect(jsonPath("$.error").isNotEmpty());
    }

    @Test
    void sendMessage_estudianteSuplantaPsicologo_retorna403YSinMutar() throws Exception {
        UUID psicologoId = UUID.randomUUID();
        UUID estudianteId = UUID.randomUUID();
        Map<UUID, UsuarioResumenDto> usuarios = new HashMap<>();
        registrarUsuario(usuarios, psicologoId, "PSICOLOGO", true);

        SupportChatConfiguration config = new SupportChatConfiguration();
        ChatSessionAppService appService = config.chatSessionAppService(
                config.chatSessionRepository(),
                stubConUsuarios(usuarios));
        UUID chatId = appService.startChat(new StartChatRequest(psicologoId));
        MockMvc mockMvc = crearMockMvc(appService);

        mockMvc.perform(post("/api/v1/support-chats/" + chatId + "/messages")
                        .requestAttr(AutorizacionRequestHelper.ATTR_ESTUDIANTE_ID, estudianteId)
                        .requestAttr(AutorizacionRequestHelper.ATTR_ROL, "ESTUDIANTE")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\":\"Intento de suplantacion\",\"senderRole\":\"PSYCHOLOGIST\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value("ACCESO_DENEGADO"))
                .andExpect(jsonPath("$.error").isNotEmpty())
                .andExpect(jsonPath("$.mensaje").isNotEmpty());

        assertTrue(appService.getChat(chatId).getMessages().isEmpty());

        mockMvc.perform(post("/api/v1/support-chats/" + chatId + "/messages")
                        .requestAttr(AutorizacionRequestHelper.ATTR_ESTUDIANTE_ID, estudianteId)
                        .requestAttr(AutorizacionRequestHelper.ATTR_ROL, "ESTUDIANTE")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\":\"Mensaje legitimo de estudiante\",\"senderRole\":\"STUDENT\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.messages.length()").value(1));

        mockMvc.perform(post("/api/v1/support-chats/" + chatId + "/messages")
                        .requestAttr(AutorizacionRequestHelper.ATTR_ESTUDIANTE_ID, psicologoId)
                        .requestAttr(AutorizacionRequestHelper.ATTR_ROL, "PSICOLOGO")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\":\"Respuesta del psicologo\",\"senderRole\":\"PSYCHOLOGIST\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.messages.length()").value(2));
    }

    @Test
    void getActiveChatsByPsychologist_autorizacion403Y200() throws Exception {
        UUID psicologoId = UUID.randomUUID();
        UUID otroPsicologoId = UUID.randomUUID();
        UUID estudianteId = UUID.randomUUID();
        Map<UUID, UsuarioResumenDto> usuarios = new HashMap<>();
        registrarUsuario(usuarios, psicologoId, "PSICOLOGO", true);

        SupportChatConfiguration config = new SupportChatConfiguration();
        ChatSessionAppService appService = config.chatSessionAppService(
                config.chatSessionRepository(),
                stubConUsuarios(usuarios));
        appService.startChat(new StartChatRequest(psicologoId));
        MockMvc mockMvc = crearMockMvc(appService);

        mockMvc.perform(get("/api/v1/support-chats/psychologists/" + psicologoId + "/active")
                        .requestAttr(AutorizacionRequestHelper.ATTR_ESTUDIANTE_ID, estudianteId)
                        .requestAttr(AutorizacionRequestHelper.ATTR_ROL, "ESTUDIANTE"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value("ACCESO_DENEGADO"))
                .andExpect(jsonPath("$.error").isNotEmpty());

        mockMvc.perform(get("/api/v1/support-chats/psychologists/" + psicologoId + "/active")
                        .requestAttr(AutorizacionRequestHelper.ATTR_ESTUDIANTE_ID, otroPsicologoId)
                        .requestAttr(AutorizacionRequestHelper.ATTR_ROL, "PSICOLOGO"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value("ACCESO_DENEGADO"))
                .andExpect(jsonPath("$.error").isNotEmpty());

        mockMvc.perform(get("/api/v1/support-chats/psychologists/" + psicologoId + "/active")
                        .requestAttr(AutorizacionRequestHelper.ATTR_ESTUDIANTE_ID, psicologoId)
                        .requestAttr(AutorizacionRequestHelper.ATTR_ROL, "PSICOLOGO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].psychologistId").value(psicologoId.toString()));
    }

    @Test
    void supportChatDemoRunner_ejecutaDemoSinErrores() {
        // Arrange
        UUID demoPsychologist = UUID.fromString("11111111-1111-1111-1111-111111111111");
        Map<UUID, UsuarioResumenDto> usuarios = new HashMap<>();
        registrarUsuario(usuarios, demoPsychologist, "PSICOLOGO", true);

        SupportChatConfiguration config = new SupportChatConfiguration();
        ChatSessionAppService appService = config.chatSessionAppService(
                config.chatSessionRepository(),
                stubConUsuarios(usuarios));
        SupportChatDemoRunner runner = new SupportChatDemoRunner(appService);

        // Act
        runner.run();

        // Assert
        assertEquals(1, appService.getActiveChatsByPsychologist(demoPsychologist).size());
    }
}
