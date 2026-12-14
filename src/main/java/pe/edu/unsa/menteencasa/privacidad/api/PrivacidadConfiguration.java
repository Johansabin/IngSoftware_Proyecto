package pe.edu.unsa.menteencasa.privacidad.api;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import pe.edu.unsa.menteencasa.privacidad.application.PoliticaPrivacidadAppService;
import pe.edu.unsa.menteencasa.privacidad.application.PoliticaPrivacidadAppServiceImpl;
import pe.edu.unsa.menteencasa.privacidad.application.PrivacidadConsultaApi;
import pe.edu.unsa.menteencasa.privacidad.application.PrivacidadConsultaServiceImpl;
import pe.edu.unsa.menteencasa.privacidad.domain.PoliticaPrivacidad;
import pe.edu.unsa.menteencasa.privacidad.domain.PoliticaPrivacidadRepository;
import pe.edu.unsa.menteencasa.privacidad.infrastructure.InMemoryPoliticaPrivacidadRepository;

@Configuration
public class PrivacidadConfiguration {

    @Bean
    public PoliticaPrivacidadRepository politicaPrivacidadRepository() {
        PoliticaPrivacidadRepository repositorio = new InMemoryPoliticaPrivacidadRepository();
        // Política inicial para que la API tenga una vigente al arrancar.
        repositorio.guardar(new PoliticaPrivacidad(
                "1.0", "Consentimiento para el tratamiento de datos emocionales del estudiante."));
        return repositorio;
    }

    @Bean
    public PoliticaPrivacidadAppService politicaPrivacidadAppService(PoliticaPrivacidadRepository repositorio) {
        return new PoliticaPrivacidadAppServiceImpl(repositorio);
    }

    @Bean
    public PrivacidadConsultaApi privacidadConsultaApi(PoliticaPrivacidadRepository repositorio) {
        return new PrivacidadConsultaServiceImpl(repositorio);
    }
}