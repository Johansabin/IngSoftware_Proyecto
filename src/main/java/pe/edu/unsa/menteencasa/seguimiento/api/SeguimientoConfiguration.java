package pe.edu.unsa.menteencasa.seguimiento.api;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import pe.edu.unsa.menteencasa.seguimiento.application.BitacoraEmocionalAppService;
import pe.edu.unsa.menteencasa.seguimiento.application.BitacoraEmocionalAppServiceImpl;
import pe.edu.unsa.menteencasa.seguimiento.domain.AnalisisEmocionalService;
import pe.edu.unsa.menteencasa.seguimiento.domain.BitacoraEmocionalRepository;
import pe.edu.unsa.menteencasa.seguimiento.infrastructure.InMemoryBitacoraEmocionalRepository;

/**
 * Cableado manual de dependencias del módulo de Seguimiento Emocional (BC2).
 */
@Configuration
public class SeguimientoConfiguration {

    @Bean
    public BitacoraEmocionalRepository bitacoraEmocionalRepository() {
        return new InMemoryBitacoraEmocionalRepository();
    }

    @Bean
    public AnalisisEmocionalService analisisEmocionalService() {
        return new AnalisisEmocionalService();
    }

    @Bean
    public BitacoraEmocionalAppService bitacoraEmocionalAppService(
            BitacoraEmocionalRepository bitacoraEmocionalRepository,
            AnalisisEmocionalService analisisEmocionalService) {
        return new BitacoraEmocionalAppServiceImpl(bitacoraEmocionalRepository, analisisEmocionalService);
    }
}
