package pe.edu.unsa.menteencasa.soportechat.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import pe.edu.unsa.menteencasa.MenteEnCasaApplication;
import pe.edu.unsa.menteencasa.autenticacion.application.UsuarioConsultaApi;
import pe.edu.unsa.menteencasa.privacidad.application.PrivacidadConsultaApi;
import pe.edu.unsa.menteencasa.soportechat.application.ChatSessionAppService;
import pe.edu.unsa.menteencasa.soportechat.domain.ChatSessionRepository;

@SpringBootTest(classes = MenteEnCasaApplication.class)
class SupportChatApplicationStartupTest {

    @Autowired
    private ChatSessionRepository chatSessionRepository;

    @Autowired
    private ChatSessionAppService chatSessionAppService;

    @Autowired
    private SupportChatController supportChatController;

    @Autowired
    private UsuarioConsultaApi usuarioConsultaApi;

    @Autowired
    private PrivacidadConsultaApi privacidadConsultaApi;

    @Test
    void contextoSpringArrancaConBeansYDemoRunnerActivos() {
        UUID demoPsychologist = UUID.fromString("11111111-1111-1111-1111-111111111111");

        assertNotNull(chatSessionRepository);
        assertNotNull(chatSessionAppService);
        assertNotNull(supportChatController);
        assertNotNull(usuarioConsultaApi);
        assertNotNull(privacidadConsultaApi);
        assertTrue(usuarioConsultaApi.buscarResumenPorId(demoPsychologist).isPresent());
        assertEquals(1, chatSessionAppService.getActiveChatsByPsychologist(demoPsychologist).size());
    }
}
