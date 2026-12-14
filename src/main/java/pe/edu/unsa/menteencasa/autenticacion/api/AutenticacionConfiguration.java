package pe.edu.unsa.menteencasa.autenticacion.api;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import pe.edu.unsa.menteencasa.autenticacion.application.AutenticacionAppService;
import pe.edu.unsa.menteencasa.autenticacion.application.AutenticacionAppServiceImpl;
import pe.edu.unsa.menteencasa.autenticacion.application.JwtTokenPort;
import pe.edu.unsa.menteencasa.autenticacion.application.PasswordHasherPort;
import pe.edu.unsa.menteencasa.autenticacion.application.UsuarioConsultaApi;
import pe.edu.unsa.menteencasa.autenticacion.application.UsuarioConsultaServiceImpl;
import pe.edu.unsa.menteencasa.autenticacion.domain.SesionRepository;
import pe.edu.unsa.menteencasa.autenticacion.domain.UsuarioRepository;
import pe.edu.unsa.menteencasa.autenticacion.infrastructure.HmacJwtTokenProvider;
import pe.edu.unsa.menteencasa.autenticacion.infrastructure.InMemorySesionRepository;
import pe.edu.unsa.menteencasa.autenticacion.infrastructure.InMemoryUsuarioRepository;
import pe.edu.unsa.menteencasa.autenticacion.infrastructure.Pbkdf2PasswordHasher;

@Configuration
public class AutenticacionConfiguration {
    @Bean
    public SesionRepository sesionRepository() {
        return new InMemorySesionRepository();
    }

    @Bean
    public PasswordHasherPort passwordHasherPort() {
        return new Pbkdf2PasswordHasher();
    }

    @Bean
    public UsuarioRepository usuarioRepository(PasswordHasherPort passwordHasher) {
        return new InMemoryUsuarioRepository(passwordHasher);
    }

    @Bean
    public UsuarioConsultaApi usuarioConsultaApi(UsuarioRepository usuarioRepository) {
        return new UsuarioConsultaServiceImpl(usuarioRepository);
    }

    @Bean
    public JwtTokenPort jwtTokenPort(
            @Value("${menteencasa.jwt.secret:MenteEnCasaUNSA2026ClaveSecretaJWTMuySeguraParaHS256!}") String secret,
            @Value("${menteencasa.jwt.expiration-seconds:3600}") long exp
    ) {
        return new HmacJwtTokenProvider(secret, exp);
    }

    @Bean
    public AutenticacionAppService autenticacionAppService(
            SesionRepository repo,
            UsuarioRepository usuarioRepository,
            PasswordHasherPort passwordHasher,
            JwtTokenPort jwt
    ) {
        return new AutenticacionAppServiceImpl(repo, usuarioRepository, passwordHasher, jwt);
    }

    @Bean
    public FilterRegistrationBean<JwtAuthenticationFilter> jwtAuthenticationFilterRegistration(JwtTokenPort jwt) {
        FilterRegistrationBean<JwtAuthenticationFilter> reg = new FilterRegistrationBean<>();
        reg.setFilter(new JwtAuthenticationFilter(jwt));
        reg.addUrlPatterns("/api/v1/*");
        reg.setOrder(1);
        return reg;
    }
}
