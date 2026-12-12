package pe.edu.unsa.menteencasa.notificaciones.api;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import pe.edu.unsa.menteencasa.notificaciones.application.RecordatorioAppServiceImpl;
import pe.edu.unsa.menteencasa.notificaciones.infrastructure.InMemoryRecordatorioRepository;

import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class RecordatorioControllerTest {

    private MockMvc mockMvc;
    private RecordatorioAppServiceImpl appService;

    @BeforeEach
    void setUp() {
        InMemoryRecordatorioRepository repository = new InMemoryRecordatorioRepository();
        appService = new RecordatorioAppServiceImpl(repository);
        RecordatorioController controller = new RecordatorioController(appService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new NotificacionesExceptionHandler())
                .build();
    }

    @Test
    void crearRecordatorioValidoDevuelve201() throws Exception {
        UUID estudianteId = UUID.randomUUID();
        String payload = """
                {
                  "estudianteId": "%s",
                  "mensaje": "Registrar estado emocional del dia",
                  "fechaProgramada": "2027-01-15T18:00:00"
                }
                """.formatted(estudianteId);

        mockMvc.perform(post("/api/v1/notificaciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.estudianteId", is(estudianteId.toString())))
                .andExpect(jsonPath("$.mensaje", is("Registrar estado emocional del dia")))
                .andExpect(jsonPath("$.activo", is(true)));
    }

    @Test
    void crearRecordatorioConMensajeVacioDevuelve400() throws Exception {
        UUID estudianteId = UUID.randomUUID();
        String payload = """
                {
                  "estudianteId": "%s",
                  "mensaje": "",
                  "fechaProgramada": "2027-01-15T18:00:00"
                }
                """.formatted(estudianteId);

        mockMvc.perform(post("/api/v1/notificaciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", notNullValue()));
    }

    @Test
    void listarYObtenerYDesactivarYEliminarRecordatorioFlujoCompleto() throws Exception {
        UUID estudianteId = UUID.randomUUID();
        UUID id = appService.crearRecordatorio(
                new pe.edu.unsa.menteencasa.notificaciones.application.CrearRecordatorioRequest(
                        estudianteId,
                        "Pausa activa de respiracion",
                        java.time.LocalDateTime.of(2027, 2, 10, 10, 0)));

        mockMvc.perform(get("/api/v1/notificaciones")
                        .param("estudianteId", estudianteId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is(id.toString())));

        mockMvc.perform(get("/api/v1/notificaciones/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activo", is(true)));

        mockMvc.perform(patch("/api/v1/notificaciones/{id}/desactivar", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activo", is(false)));

        mockMvc.perform(delete("/api/v1/notificaciones/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/notificaciones/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error", notNullValue()));
    }

    @Test
    void desactivarRecordatorioInexistenteDevuelve404() throws Exception {
        mockMvc.perform(patch("/api/v1/notificaciones/{id}/desactivar", UUID.randomUUID()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error", notNullValue()));
    }
}
