package pe.edu.unsa.menteencasa.notificaciones.api;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import pe.edu.unsa.menteencasa.autenticacion.application.UsuarioConsultaApi;
import pe.edu.unsa.menteencasa.notificaciones.application.RecordatorioAppService;
import pe.edu.unsa.menteencasa.notificaciones.application.RecordatorioAppServiceImpl;
import pe.edu.unsa.menteencasa.notificaciones.domain.RecordatorioRepository;
import pe.edu.unsa.menteencasa.notificaciones.infrastructure.InMemoryRecordatorioRepository;

/**
 * Cableado manual de dependencias del módulo de Notificaciones.
 */
@Configuration
public class NotificacionesConfiguration {

    @Bean
    public RecordatorioRepository recordatorioRepository() {
        return new InMemoryRecordatorioRepository();
    }

    @Bean
    public RecordatorioAppService recordatorioAppService(
            RecordatorioRepository recordatorioRepository,
            UsuarioConsultaApi usuarioConsultaApi) {
        return new RecordatorioAppServiceImpl(recordatorioRepository, usuarioConsultaApi);
    }
}
