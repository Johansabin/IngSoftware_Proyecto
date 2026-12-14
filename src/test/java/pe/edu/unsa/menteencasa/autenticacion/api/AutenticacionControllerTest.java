package pe.edu.unsa.menteencasa.autenticacion.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import pe.edu.unsa.menteencasa.autenticacion.application.AutenticacionAppServiceImpl;
import pe.edu.unsa.menteencasa.autenticacion.infrastructure.HmacJwtTokenProvider;
import pe.edu.unsa.menteencasa.autenticacion.infrastructure.InMemorySesionRepository;
import pe.edu.unsa.menteencasa.autenticacion.infrastructure.InMemoryUsuarioRepository;
import pe.edu.unsa.menteencasa.autenticacion.infrastructure.Pbkdf2PasswordHasher;
import pe.edu.unsa.menteencasa.comun.AutorizacionRequestHelper;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AutenticacionControllerTest {
    private MockMvc mockMvc;
    private final ObjectMapper mapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        InMemorySesionRepository sesionRepo = new InMemorySesionRepository();
        Pbkdf2PasswordHasher hasher = new Pbkdf2PasswordHasher();
        InMemoryUsuarioRepository usuarioRepo = new InMemoryUsuarioRepository(hasher);
        HmacJwtTokenProvider jwt = new HmacJwtTokenProvider("MenteEnCasaUNSA2026ClaveSecretaJWTMuySeguraParaHS256!", 3600);
        AutenticacionAppServiceImpl service = new AutenticacionAppServiceImpl(sesionRepo, usuarioRepo, hasher, jwt);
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
                .andExpect(jsonPath("$.nombreCompleto").value("Diego Canqui"))
                .andExpect(jsonPath("$.rol").value("ESTUDIANTE"))
                .andReturn();

        String token = mapper.readTree(res.getResponse().getContentAsString()).get("token").asText();

        mockMvc.perform(get("/api/v1/auth/me").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.autenticado").value(true))
                .andExpect(jsonPath("$.rol").value("ESTUDIANTE"))
                .andExpect(request().attribute(AutorizacionRequestHelper.ATTR_ROL, "ESTUDIANTE"));

        mockMvc.perform(post("/api/v1/auth/logout").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/auth/me").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void registroPublicoCrea201RechazaDuplicado409YFormatoInvalido400() throws Exception {
        RegistrarUsuarioHttpRequest nuevo = new RegistrarUsuarioHttpRequest(
                "20265555", "Elena Quispe", "Secreta2026*", "ESTUDIANTE");

        MvcResult regRes = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(nuevo)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.codigoUniversitario").value("20265555"))
                .andExpect(jsonPath("$.nombreCompleto").value("Elena Quispe"))
                .andExpect(jsonPath("$.rol").value("ESTUDIANTE"))
                .andExpect(jsonPath("$.activo").value(true))
                .andReturn();

        String body = regRes.getResponse().getContentAsString();
        assertFalse(body.contains("Secreta2026*"));
        assertFalse(body.contains("hash"));

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(nuevo)))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(
                                new RegistrarUsuarioHttpRequest("123", "Nombre", "123456", "ESTUDIANTE"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void logoutRechaza403SiSessionIdAjenoY404SiInexistente() throws Exception {
        MvcResult estRes = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(new LoginHttpRequest("20214567", "Password123*", "127.0.0.1"))))
                .andExpect(status().isOk())
                .andReturn();
        String tokenEst = mapper.readTree(estRes.getResponse().getContentAsString()).get("token").asText();

        MvcResult psicoRes = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(new LoginHttpRequest("10000001", "Psico123*", "127.0.0.1"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rol").value("PSICOLOGO"))
                .andReturn();
        JsonNode psicoJson = mapper.readTree(psicoRes.getResponse().getContentAsString());
        UUID psicoSessionId = UUID.fromString(psicoJson.get("id").asText());

        mockMvc.perform(post("/api/v1/auth/logout")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenEst)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(new LogoutHttpRequest(psicoSessionId, null))))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/v1/auth/logout")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenEst)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(new LogoutHttpRequest(UUID.randomUUID(), null))))
                .andExpect(status().isNotFound());
    }

    @Test
    void rechazaSinTokenCredencialesInvalidasYCodigoInvalido() throws Exception {
        mockMvc.perform(get("/api/v1/auth/me")).andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(new LoginHttpRequest("123", "Password123*", "127.0.0.1"))))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(new LoginHttpRequest("20214567", "WrongPass1", "127.0.0.1"))))
                .andExpect(status().isUnauthorized());
    }
}
