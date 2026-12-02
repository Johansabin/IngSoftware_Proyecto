package pe.edu.unsa.menteencasa.soportechat.presentation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import pe.edu.unsa.menteencasa.soportechat.application.ChatSessionAppService;
import pe.edu.unsa.menteencasa.soportechat.domain.ChatSessionRepository;

@SpringBootTest(classes = MenteEnCasaSupportChatApplication.class)
class SupportChatApplicationStartupTest {

    @Autowired
    private ChatSessionRepository chatSessionRepository;

    @Autowired
    private ChatSessionAppService chatSessionAppService;

    @Autowired
    private SupportChatController supportChatController;

    @Autowired
    private SupportChatHomeController supportChatHomeController;

    @Autowired
    private MenteEnCasaModulesController modulesController;

    @Test
    void contextoSpringArrancaConBeansYDemoRunnerActivos() {
        UUID demoPsychologist = UUID.fromString("11111111-1111-1111-1111-111111111111");

        assertNotNull(chatSessionRepository);
        assertNotNull(chatSessionAppService);
        assertNotNull(supportChatController);
        assertNotNull(supportChatHomeController);
        assertNotNull(modulesController);
        assertEquals(1, chatSessionAppService.getActiveChatsByPsychologist(demoPsychologist).size());
        assertTrue(supportChatHomeController.home().contains("BC3 Soporte Chat"));
    }
}
