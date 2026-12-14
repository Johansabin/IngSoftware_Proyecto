package pe.edu.unsa.menteencasa.autenticacion.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import pe.edu.unsa.menteencasa.autenticacion.application.AutenticacionAppServiceImpl;
import pe.edu.unsa.menteencasa.autenticacion.infrastructure.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AutenticacionControllerTest {
    private MockMvc mockMvc;
    private final ObjectMapper mapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        InMemorySesionRepository repo = new InMemorySesionRepository();
        HmacJwtTokenProvider jwt = new HmacJwtTokenProvider("MenteEnCasaUNSA2026ClaveSecretaJWTMuySeguraParaHS256!", 3600);
        AutenticacionAppServiceImpl service = new AutenticacionAppServiceImpl(repo, jwt);
        mockMvc = MockMvcBuilders.standaloneSetup(new AutenticacionController(service))
                .setControllerAdvice(new AutenticacionExceptionHandler())
                .addFilters(new JwtAuthenticationFilter(jwt))
                .build();
    }

    @Test
    void flujoCompletoLoginMeLogout401() throws Exception {
        MvcResult res = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(new LoginHttpRequest("20214567", "Password123*", "127.0.0.1"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andReturn();

        String token = mapper.readTree(res.getResponse().getContentAsString()).get("token").asText();

        mockMvc.perform(get("/api/v1/auth/me").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.autenticado").value(true));

        mockMvc.perform(post("/api/v1/auth/logout").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/auth/me").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rechazaSinTokenYCodigoInvalido() throws Exception {
        mockMvc.perform(get("/api/v1/auth/me")).andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(new LoginHttpRequest("123", "Password123*", "127.0.0.1"))))
                .andExpect(status().isBadRequest());
    }
}
