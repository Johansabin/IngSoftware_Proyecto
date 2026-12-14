package pe.edu.unsa.menteencasa.soportechat.api;

import pe.edu.unsa.menteencasa.autenticacion.application.UsuarioConsultaApi;
import pe.edu.unsa.menteencasa.soportechat.application.ChatSessionAppService;
import pe.edu.unsa.menteencasa.soportechat.application.ChatSessionAppServiceImpl;
import pe.edu.unsa.menteencasa.soportechat.domain.ChatSessionRepository;
import pe.edu.unsa.menteencasa.soportechat.infrastructure.InMemoryChatSessionRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SupportChatConfiguration {

    @Bean
    public ChatSessionRepository chatSessionRepository() {
        return new InMemoryChatSessionRepository();
    }

    @Bean
    public ChatSessionAppService chatSessionAppService(
            ChatSessionRepository chatSessionRepository,
            UsuarioConsultaApi usuarioConsultaApi) {
        return new ChatSessionAppServiceImpl(chatSessionRepository, usuarioConsultaApi);
    }
}
