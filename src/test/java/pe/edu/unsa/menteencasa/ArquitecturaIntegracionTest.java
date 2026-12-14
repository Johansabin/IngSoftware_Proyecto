package pe.edu.unsa.menteencasa;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import pe.edu.unsa.menteencasa.autenticacion.application.JwtTokenPort;
import pe.edu.unsa.menteencasa.privacidad.application.PrivacidadConsultaApi;

import java.util.UUID;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = MenteEnCasaApplication.class)
@AutoConfigureMockMvc
class ArquitecturaIntegracionTest {

    private static final UUID PSICOLOGO_RODRIGO_ID =
            UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID PSICOLOGO_JOHAN_ID =
            UUID.fromString("22222222-2222-2222-2222-222222222222");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JwtTokenPort jwtTokenPort;

    @Autowired
    private PrivacidadConsultaApi privacidadConsultaApi;

    @Test
    void registroPublicoSinTokenYLoginConCuentaNueva() throws Exception {
        String registerPayload = """
                {
                  "codigoUniversitario": "20268801",
                  "nombreCompleto": "Camila Torres",
                  "contrasena": "ClaveSegura2026*",
                  "rol": "ESTUDIANTE"
                }
                """;

        MvcResult regResult = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.codigoUniversitario", is("20268801")))
                .andExpect(jsonPath("$.nombreCompleto", is("Camila Torres")))
                .andExpect(jsonPath("$.rol", is("ESTUDIANTE")))
                .andExpect(jsonPath("$.activo", is(true)))
                .andReturn();

        String regBody = regResult.getResponse().getContentAsString();
        assertFalse(regBody.contains("ClaveSegura2026*"));
        assertFalse(regBody.contains("hash"));

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerPayload))
                .andExpect(status().isConflict());

        LoginInfo nuevaCuenta = login("20268801", "ClaveSegura2026*");
        assertEquals("ESTUDIANTE", nuevaCuenta.rol());
        assertEquals("Camila Torres", nuevaCuenta.nombreCompleto());

        mockMvc.perform(get("/api/v1/auth/me")
                        .header(HttpHeaders.AUTHORIZATION, bearer(nuevaCuenta.token())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.autenticado", is(true)))
                .andExpect(jsonPath("$.rol", is("ESTUDIANTE")));
    }

    @Test
    void loginConCredencialesValidasEInvalidas() throws Exception {
        LoginInfo diego = login("20214567", "Password123*");
        assertEquals("Diego Canqui", diego.nombreCompleto());
        assertEquals("ESTUDIANTE", diego.rol());

        LoginInfo rodrigo = login("10000001", "Psico123*");
        assertEquals("Dr. Rodrigo Rogers Maslow", rodrigo.nombreCompleto());
        assertEquals("PSICOLOGO", rodrigo.rol());
        assertEquals(PSICOLOGO_RODRIGO_ID, rodrigo.estudianteId());

        String claveIncorrectaPayload = """
                {
                  "codigoUniversitario": "20214567",
                  "contrasena": "ClaveIncorrecta99*",
                  "ipOrigen": "127.0.0.1"
                }
                """;
        MvcResult errClave = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(claveIncorrectaPayload))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.codigo", is("NO_AUTORIZADO")))
                .andReturn();

        String usuarioInexistentePayload = """
                {
                  "codigoUniversitario": "20999999",
                  "contrasena": "ClaveIncorrecta99*",
                  "ipOrigen": "127.0.0.1"
                }
                """;
        MvcResult errUsuario = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(usuarioInexistentePayload))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.codigo", is("NO_AUTORIZADO")))
                .andReturn();

        String mensajeClave = objectMapper.readTree(errClave.getResponse().getContentAsString())
                .get("mensaje").asText();
        String mensajeUsuario = objectMapper.readTree(errUsuario.getResponse().getContentAsString())
                .get("mensaje").asText();
        assertEquals(mensajeUsuario, mensajeClave);
    }

    @Test
    void logoutAjenoConSessionIdDeOtroUsuarioDevuelve403() throws Exception {
        LoginInfo estudiante = login("20214567", "Password123*");
        LoginInfo psicologo = login("10000001", "Psico123*");

        String logoutAjenoPayload = """
                {
                  "sessionId": "%s"
                }
                """.formatted(psicologo.sessionId());

        mockMvc.perform(post("/api/v1/auth/logout")
                        .header(HttpHeaders.AUTHORIZATION, bearer(estudiante.token()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(logoutAjenoPayload))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo", is("ACCESO_DENEGADO")));

        mockMvc.perform(get("/api/v1/auth/me")
                        .header(HttpHeaders.AUTHORIZATION, bearer(psicologo.token())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.autenticado", is(true)));
    }

    @Test
    void comunicacionInterBcEnNotificacionesYSoporteChat() throws Exception {
        LoginInfo diego = login("20214567", "Password123*");

        UUID estudianteInexistenteId = UUID.randomUUID();
        String tokenInexistente = jwtTokenPort.generarToken(estudianteInexistenteId, "20999998", "ESTUDIANTE");
        String notifInexistentePayload = """
                {
                  "estudianteId": "%s",
                  "mensaje": "Recordatorio para inexistente",
                  "fechaProgramada": "2027-06-15T10:00:00"
                }
                """.formatted(estudianteInexistenteId);

        mockMvc.perform(post("/api/v1/notificaciones")
                        .header(HttpHeaders.AUTHORIZATION, bearer(tokenInexistente))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(notifInexistentePayload))
                .andExpect(status().isNotFound());

        String notifDiegoPayload = """
                {
                  "estudianteId": "%s",
                  "mensaje": "Respirar profundo 5 minutos",
                  "fechaProgramada": "2027-06-15T10:00:00"
                }
                """.formatted(diego.estudianteId());

        mockMvc.perform(post("/api/v1/notificaciones")
                        .header(HttpHeaders.AUTHORIZATION, bearer(diego.token()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(notifDiegoPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estudianteId", is(diego.estudianteId().toString())))
                .andExpect(jsonPath("$.activo", is(true)));

        mockMvc.perform(post("/api/v1/support-chats")
                        .header(HttpHeaders.AUTHORIZATION, bearer(diego.token()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"psychologistId\": \"" + UUID.randomUUID() + "\"}"))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/api/v1/support-chats")
                        .header(HttpHeaders.AUTHORIZATION, bearer(diego.token()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"psychologistId\": \"" + diego.estudianteId() + "\"}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/v1/support-chats")
                        .header(HttpHeaders.AUTHORIZATION, bearer(diego.token()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"psychologistId\": \"" + PSICOLOGO_RODRIGO_ID + "\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.psychologistId", is(PSICOLOGO_RODRIGO_ID.toString())))
                .andExpect(jsonPath("$.status", is("ACTIVE")));
    }

    @Test
    void autorizacion403PropiedadEnSeguimientoNotificacionesYPrivacidad() throws Exception {
        LoginInfo diego = login("20214567", "Password123*");
        LoginInfo villanueva = login("20261234", "password");

        UUID otroEstudianteId = villanueva.estudianteId();

        // BC2 Seguimiento Emocional: ESTUDIANTE sobre otro estudiante -> 403
        String emocionPayload = """
                {
                  "fecha": "2026-04-10",
                  "tipo": "ansiedad",
                  "valorEscala": 3,
                  "descripcion": "Antes del examen"
                }
                """;
        mockMvc.perform(post("/api/v1/seguimiento/{id}/emociones", otroEstudianteId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(diego.token()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(emocionPayload))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo", is("ACCESO_DENEGADO")));

        mockMvc.perform(get("/api/v1/seguimiento/{id}/historial", otroEstudianteId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(diego.token())))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/seguimiento/{id}/resumen-semanal", otroEstudianteId)
                        .param("semana", "2026-04-06")
                        .header(HttpHeaders.AUTHORIZATION, bearer(diego.token())))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/seguimiento/{id}/patrones-estres", otroEstudianteId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(diego.token())))
                .andExpect(status().isForbidden());

        // BC5 Notificaciones: ESTUDIANTE sobre otro estudiante y sobre recordatorio ajeno -> 403
        String notifAjenaPayload = """
                {
                  "estudianteId": "%s",
                  "mensaje": "No autorizado",
                  "fechaProgramada": "2027-07-01T08:00:00"
                }
                """.formatted(otroEstudianteId);
        mockMvc.perform(post("/api/v1/notificaciones")
                        .header(HttpHeaders.AUTHORIZATION, bearer(diego.token()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(notifAjenaPayload))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo", is("ACCESO_DENEGADO")));

        mockMvc.perform(get("/api/v1/notificaciones")
                        .param("estudianteId", otroEstudianteId.toString())
                        .header(HttpHeaders.AUTHORIZATION, bearer(diego.token())))
                .andExpect(status().isForbidden());

        String notifPropiaVillanueva = """
                {
                  "estudianteId": "%s",
                  "mensaje": "Recordatorio propio",
                  "fechaProgramada": "2027-07-01T08:00:00"
                }
                """.formatted(otroEstudianteId);
        MvcResult notifCreadaRes = mockMvc.perform(post("/api/v1/notificaciones")
                        .header(HttpHeaders.AUTHORIZATION, bearer(villanueva.token()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(notifPropiaVillanueva))
                .andExpect(status().isCreated())
                .andReturn();
        UUID notifAjenaId = UUID.fromString(
                objectMapper.readTree(notifCreadaRes.getResponse().getContentAsString()).get("id").asText());

        mockMvc.perform(get("/api/v1/notificaciones/{id}", notifAjenaId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(diego.token())))
                .andExpect(status().isForbidden());
        mockMvc.perform(patch("/api/v1/notificaciones/{id}/desactivar", notifAjenaId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(diego.token())))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/v1/notificaciones/{id}", notifAjenaId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(diego.token())))
                .andExpect(status().isForbidden());

        // BC6 Privacidad: ESTUDIANTE sobre otro estudiante -> 403; propio -> 201 + PrivacidadConsultaApi
        String consentimientoAjenoPayload = """
                {
                  "estudianteId": "%s",
                  "aceptado": true
                }
                """.formatted(otroEstudianteId);
        mockMvc.perform(post("/api/v1/privacidad/consentimientos")
                        .header(HttpHeaders.AUTHORIZATION, bearer(diego.token()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(consentimientoAjenoPayload))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error", is("ACCESO_DENEGADO")));

        String consentimientoPropioPayload = """
                {
                  "estudianteId": "%s",
                  "aceptado": true
                }
                """.formatted(diego.estudianteId());
        mockMvc.perform(post("/api/v1/privacidad/consentimientos")
                        .header(HttpHeaders.AUTHORIZATION, bearer(diego.token()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(consentimientoPropioPayload))
                .andExpect(status().isCreated());

        assertTrue(privacidadConsultaApi.tieneConsentimientoVigente(diego.estudianteId()));
        assertFalse(privacidadConsultaApi.tieneConsentimientoVigente(UUID.randomUUID()));
    }

    @Test
    void autorizacion403PorRolEnSoporteChatYRecomendaciones() throws Exception {
        LoginInfo diego = login("20214567", "Password123*");
        LoginInfo rodrigo = login("10000001", "Psico123*");

        // BC3 Soporte Chat: ESTUDIANTE no puede enviar como PSYCHOLOGIST ni listar activos; PSICOLOGO solo los propios
        MvcResult chatRes = mockMvc.perform(post("/api/v1/support-chats")
                        .header(HttpHeaders.AUTHORIZATION, bearer(diego.token()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"psychologistId\": \"" + PSICOLOGO_RODRIGO_ID + "\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        UUID chatId = UUID.fromString(
                objectMapper.readTree(chatRes.getResponse().getContentAsString()).get("id").asText());

        mockMvc.perform(post("/api/v1/support-chats/{chatId}/messages", chatId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(diego.token()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\": \"Suplantando psicologo\", \"senderRole\": \"PSYCHOLOGIST\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo", is("ACCESO_DENEGADO")));

        mockMvc.perform(get("/api/v1/support-chats/psychologists/{psychologistId}/active", PSICOLOGO_RODRIGO_ID)
                        .header(HttpHeaders.AUTHORIZATION, bearer(diego.token())))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo", is("ACCESO_DENEGADO")));

        mockMvc.perform(get("/api/v1/support-chats/psychologists/{psychologistId}/active", PSICOLOGO_RODRIGO_ID)
                        .header(HttpHeaders.AUTHORIZATION, bearer(rodrigo.token())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));

        mockMvc.perform(get("/api/v1/support-chats/psychologists/{psychologistId}/active", PSICOLOGO_JOHAN_ID)
                        .header(HttpHeaders.AUTHORIZATION, bearer(rodrigo.token())))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo", is("ACCESO_DENEGADO")));

        // BC4 Recomendaciones: ESTUDIANTE -> 403 en POST/DELETE y 200 en GET; PSICOLOGO -> 201/204
        String recomendacionPayload = """
                {
                  "titulo": "Pausa activa",
                  "contenido": "Estira cuello y hombros durante 5 minutos",
                  "tipo": "ACTIVIDAD"
                }
                """;
        mockMvc.perform(post("/api/v1/recomendaciones")
                        .header(HttpHeaders.AUTHORIZATION, bearer(diego.token()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(recomendacionPayload))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error", is("ACCESO_DENEGADO")));

        mockMvc.perform(delete("/api/v1/recomendaciones/{id}", UUID.randomUUID())
                        .header(HttpHeaders.AUTHORIZATION, bearer(diego.token())))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error", is("ACCESO_DENEGADO")));

        MvcResult recCreadaRes = mockMvc.perform(post("/api/v1/recomendaciones")
                        .header(HttpHeaders.AUTHORIZATION, bearer(rodrigo.token()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(recomendacionPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.titulo", is("Pausa activa")))
                .andReturn();
        UUID recomendacionId = UUID.fromString(
                objectMapper.readTree(recCreadaRes.getResponse().getContentAsString()).get("id").asText());

        mockMvc.perform(get("/api/v1/recomendaciones")
                        .header(HttpHeaders.AUTHORIZATION, bearer(diego.token())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));

        mockMvc.perform(delete("/api/v1/recomendaciones/{id}", recomendacionId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(diego.token())))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/v1/recomendaciones/{id}", recomendacionId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(rodrigo.token())))
                .andExpect(status().isNoContent());
    }

    private LoginInfo login(String codigoUniversitario, String contrasena) throws Exception {
        String payload = """
                {
                  "codigoUniversitario": "%s",
                  "contrasena": "%s",
                  "ipOrigen": "127.0.0.1"
                }
                """.formatted(codigoUniversitario, contrasena);

        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return new LoginInfo(
                json.get("token").asText(),
                UUID.fromString(json.get("estudianteId").asText()),
                UUID.fromString(json.get("id").asText()),
                json.get("rol").asText(),
                json.get("nombreCompleto").asText()
        );
    }

    private static String bearer(String token) {
        return "Bearer " + token;
    }

    private record LoginInfo(
            String token,
            UUID estudianteId,
            UUID sessionId,
            String rol,
            String nombreCompleto
    ) {
    }
}
