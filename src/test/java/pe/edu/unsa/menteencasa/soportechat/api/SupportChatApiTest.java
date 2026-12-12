package pe.edu.unsa.menteencasa.soportechat.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import pe.edu.unsa.menteencasa.soportechat.application.ChatSessionAppService;
import pe.edu.unsa.menteencasa.soportechat.domain.ChatSessionRepository;
import pe.edu.unsa.menteencasa.soportechat.domain.ChatSessionStatus;
import pe.edu.unsa.menteencasa.soportechat.domain.SenderRole;

class SupportChatApiTest {

    @Test
    void supportChatController_flujoCompletoHttpYDtos() {
        // Arrange
        SupportChatConfiguration config = new SupportChatConfiguration();
        ChatSessionRepository repository = config.chatSessionRepository();
        ChatSessionAppService appService = config.chatSessionAppService(repository);
        SupportChatController controller = new SupportChatController(appService);

        UUID psicologoId = UUID.randomUUID();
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
        SupportChatConfiguration config = new SupportChatConfiguration();
        ChatSessionAppService appService = config.chatSessionAppService(config.chatSessionRepository());
        MockMvc mockMvc = MockMvcBuilders
                .standaloneSetup(new SupportChatController(appService))
                .setControllerAdvice(new SupportChatExceptionHandler())
                .build();

        UUID psicologoId = UUID.randomUUID();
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
    void supportChatDemoRunner_ejecutaDemoSinErrores() {
        // Arrange
        SupportChatConfiguration config = new SupportChatConfiguration();
        ChatSessionAppService appService = config.chatSessionAppService(config.chatSessionRepository());
        SupportChatDemoRunner runner = new SupportChatDemoRunner(appService);

        // Act
        runner.run();

        // Assert
        UUID demoPsychologist = UUID.fromString("11111111-1111-1111-1111-111111111111");
        assertEquals(1, appService.getActiveChatsByPsychologist(demoPsychologist).size());
    }
}
