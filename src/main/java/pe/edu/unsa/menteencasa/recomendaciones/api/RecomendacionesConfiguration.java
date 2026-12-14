package pe.edu.unsa.menteencasa.recomendaciones.api;

import pe.edu.unsa.menteencasa.recomendaciones.domain.Recomendacion;
import pe.edu.unsa.menteencasa.recomendaciones.domain.RecomendacionRepository;
import pe.edu.unsa.menteencasa.recomendaciones.domain.TiposRecomendacion;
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
        InMemoryRecomendacionRepository repositorio = new InMemoryRecomendacionRepository();
        repositorio.guardar(new Recomendacion(
                "Respiración 4-7-8 antes de estudiar",
                "Inhala en 4 segundos, sostén el aire 7 segundos y exhala despacio en 8 segundos durante 3 ciclos para reducir la tensión.",
                TiposRecomendacion.ACTIVIDAD));
        repositorio.guardar(new Recomendacion(
                "Pausa activa de 5 minutos",
                "Aléjate de la pantalla cada 50 minutos de estudio, estira hombros y espalda, e hidrátate antes de retomar.",
                TiposRecomendacion.ACTIVIDAD));
        repositorio.guardar(new Recomendacion(
                "Divide los pendientes en pasos pequeños",
                "Cuando la carga académica abrume, anota solo las 2 tareas más urgentes del día y concéntrate en completar la primera.",
                TiposRecomendacion.CONSEJO));
        return repositorio;
    }

    @Bean
    public RecomendacionAppService recomendacionAppService(RecomendacionRepository recomendacionRepository) {
        return new RecomendacionAppServiceImpl(recomendacionRepository);
    }
}
