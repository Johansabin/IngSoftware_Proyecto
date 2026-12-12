package pe.edu.unsa.menteencasa.recomendaciones.api;

import pe.edu.unsa.menteencasa.recomendaciones.domain.RecomendacionRepository;
import pe.edu.unsa.menteencasa.recomendaciones.application.RecomendacionAppService;
import pe.edu.unsa.menteencasa.recomendaciones.application.RecomendacionAppServiceImpl;
import pe.edu.unsa.menteencasa.recomendaciones.infrastructure.InMemoryRecomendacionRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Cableado de dependencias del bounded context de Recomendaciones.
 * Sigue el patron de {@code SupportChatConfiguration} en BC3.
 */
@Configuration
public class RecomendacionesConfiguration {

    @Bean
    public RecomendacionRepository recomendacionRepository() {
        return new InMemoryRecomendacionRepository();
    }

    @Bean
    public RecomendacionAppService recomendacionAppService(RecomendacionRepository recomendacionRepository) {
        return new RecomendacionAppServiceImpl(recomendacionRepository);
    }
}
