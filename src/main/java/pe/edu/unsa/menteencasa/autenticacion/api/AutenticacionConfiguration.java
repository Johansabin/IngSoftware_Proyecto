package pe.edu.unsa.menteencasa.autenticacion.api;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import pe.edu.unsa.menteencasa.autenticacion.application.*;
import pe.edu.unsa.menteencasa.autenticacion.domain.SesionRepository;
import pe.edu.unsa.menteencasa.autenticacion.infrastructure.*;

@Configuration
public class AutenticacionConfiguration {
    @Bean
    public SesionRepository sesionRepository() { return new InMemorySesionRepository(); }

    @Bean
    public JwtTokenPort jwtTokenPort(
            @Value("${menteencasa.jwt.secret:MenteEnCasaUNSA2026ClaveSecretaJWTMuySeguraParaHS256!}") String secret,
            @Value("${menteencasa.jwt.expiration-seconds:3600}") long exp
    ) { return new HmacJwtTokenProvider(secret, exp); }

    @Bean
    public AutenticacionAppService autenticacionAppService(SesionRepository repo, JwtTokenPort jwt) {
        return new AutenticacionAppServiceImpl(repo, jwt);
    }

    @Bean
    public FilterRegistrationBean<JwtAuthenticationFilter> jwtAuthenticationFilterRegistration(JwtTokenPort jwt) {
        FilterRegistrationBean<JwtAuthenticationFilter> reg = new FilterRegistrationBean<>();
        reg.setFilter(new JwtAuthenticationFilter(jwt));
        reg.addUrlPatterns("/api/v1/*");
        reg.setOrder(1);
        return reg;
    }

    @Bean
    public WebMvcConfigurer autenticacionCorsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/api/v1/**")
                        .allowedOrigins(
                                "http://localhost:8080",
                                "http://localhost:5500",
                                "http://localhost:3000",
                                "http://127.0.0.1:8080",
                                "http://127.0.0.1:5500",
                                "http://127.0.0.1:3000")
                        .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                        .allowedHeaders("*").exposedHeaders("Authorization");
            }
        };
    }
}
