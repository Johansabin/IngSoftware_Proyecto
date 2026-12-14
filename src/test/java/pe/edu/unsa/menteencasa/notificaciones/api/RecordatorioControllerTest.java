package pe.edu.unsa.menteencasa.notificaciones.api;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import pe.edu.unsa.menteencasa.autenticacion.application.UsuarioConsultaApi;
import pe.edu.unsa.menteencasa.autenticacion.application.UsuarioResumenDto;
import pe.edu.unsa.menteencasa.comun.AutorizacionRequestHelper;
import pe.edu.unsa.menteencasa.notificaciones.application.CrearRecordatorioRequest;
import pe.edu.unsa.menteencasa.notificaciones.application.RecordatorioAppServiceImpl;
import pe.edu.unsa.menteencasa.notificaciones.infrastructure.InMemoryRecordatorioRepository;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class RecordatorioControllerTest {

    private MockMvc mockMvc;
    private RecordatorioAppServiceImpl appService;
    private Map<UUID, UsuarioResumenDto> usuariosStub;

    @BeforeEach
    void setUp() {
        InMemoryRecordatorioRepository repository = new InMemoryRecordatorioRepository();
        usuariosStub = new HashMap<>();
        UsuarioConsultaApi usuarioConsultaApi = id -> Optional.ofNullable(usuariosStub.get(id));
        appService = new RecordatorioAppServiceImpl(repository, usuarioConsultaApi);
        RecordatorioController controller = new RecordatorioController(appService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new NotificacionesExceptionHandler())
                .build();
    }

    private UUID registrarEstudianteStub() {
        UUID estudianteId = UUID.randomUUID();
        usuariosStub.put(estudianteId, new UsuarioResumenDto(
                estudianteId, "20214567", "Estudiante Prueba", "ESTUDIANTE", true));
        return estudianteId;
    }

    @Test
    void crearRecordatorioValidoDevuelve201() throws Exception {
        UUID estudianteId = registrarEstudianteStub();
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
        UUID estudianteId = registrarEstudianteStub();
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
    void crearRecordatorioParaEstudianteInexistenteDevuelve404() throws Exception {
        UUID estudianteInexistente = UUID.randomUUID();
        String payload = """
                {
                  "estudianteId": "%s",
                  "mensaje": "Recordatorio para usuario inexistente",
                  "fechaProgramada": "2027-01-15T18:00:00"
                }
                """.formatted(estudianteInexistente);

        mockMvc.perform(post("/api/v1/notificaciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error", notNullValue()));
    }

    @Test
    void listarYObtenerYDesactivarYEliminarRecordatorioFlujoCompleto() throws Exception {
        UUID estudianteId = registrarEstudianteStub();
        UUID id = appService.crearRecordatorio(
                new CrearRecordatorioRequest(
                        estudianteId,
                        "Pausa activa de respiracion",
                        LocalDateTime.of(2027, 2, 10, 10, 0)));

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
        mockMvc.perform(patch("/api/v1/notificaciones/{id}/desactivar", UUID.randomUUID())
                        .requestAttr(AutorizacionRequestHelper.ATTR_ESTUDIANTE_ID, UUID.randomUUID())
                        .requestAttr(AutorizacionRequestHelper.ATTR_ROL, "ESTUDIANTE"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error", notNullValue()));
    }

    @Test
    void crearRecordatorioParaOtroEstudianteConJwtDevuelve403() throws Exception {
        UUID estudianteAutenticado = registrarEstudianteStub();
        UUID otroEstudiante = registrarEstudianteStub();
        String payload = """
                {
                  "estudianteId": "%s",
                  "mensaje": "Intento en cuenta ajena",
                  "fechaProgramada": "2027-01-15T18:00:00"
                }
                """.formatted(otroEstudiante);

        mockMvc.perform(post("/api/v1/notificaciones")
                        .requestAttr(AutorizacionRequestHelper.ATTR_ESTUDIANTE_ID, estudianteAutenticado)
                        .requestAttr(AutorizacionRequestHelper.ATTR_ROL, "ESTUDIANTE")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo", is("ACCESO_DENEGADO")))
                .andExpect(jsonPath("$.error", notNullValue()))
                .andExpect(jsonPath("$.mensaje", notNullValue()));

        assertTrue(appService.listarPorEstudiante(otroEstudiante).isEmpty());
    }

    @Test
    void listarRecordatoriosDeOtroEstudianteConJwtDevuelve403() throws Exception {
        UUID estudianteAutenticado = registrarEstudianteStub();
        UUID otroEstudiante = registrarEstudianteStub();

        mockMvc.perform(get("/api/v1/notificaciones")
                        .param("estudianteId", otroEstudiante.toString())
                        .requestAttr(AutorizacionRequestHelper.ATTR_ESTUDIANTE_ID, estudianteAutenticado)
                        .requestAttr(AutorizacionRequestHelper.ATTR_ROL, "ESTUDIANTE"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo", is("ACCESO_DENEGADO")));
    }

    @Test
    void operarRecordatorioAjenoConJwtDevuelve403SinMutarEstado() throws Exception {
        UUID propietarioId = registrarEstudianteStub();
        UUID otroUsuarioId = registrarEstudianteStub();
        UUID id = appService.crearRecordatorio(
                new CrearRecordatorioRequest(
                        propietarioId,
                        "Recordatorio privado",
                        LocalDateTime.of(2027, 3, 1, 9, 0)));

        mockMvc.perform(get("/api/v1/notificaciones/{id}", id)
                        .requestAttr(AutorizacionRequestHelper.ATTR_ESTUDIANTE_ID, otroUsuarioId)
                        .requestAttr(AutorizacionRequestHelper.ATTR_ROL, "ESTUDIANTE"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo", is("ACCESO_DENEGADO")));

        mockMvc.perform(patch("/api/v1/notificaciones/{id}/desactivar", id)
                        .requestAttr(AutorizacionRequestHelper.ATTR_ESTUDIANTE_ID, otroUsuarioId)
                        .requestAttr(AutorizacionRequestHelper.ATTR_ROL, "ESTUDIANTE"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo", is("ACCESO_DENEGADO")));

        mockMvc.perform(delete("/api/v1/notificaciones/{id}", id)
                        .requestAttr(AutorizacionRequestHelper.ATTR_ESTUDIANTE_ID, otroUsuarioId)
                        .requestAttr(AutorizacionRequestHelper.ATTR_ROL, "ESTUDIANTE"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo", is("ACCESO_DENEGADO")));

        assertTrue(appService.obtenerRecordatorio(id).isActivo());
    }

    @Test
    void propietarioAutenticadoPuedeOperarSuRecordatorio() throws Exception {
        UUID propietarioId = registrarEstudianteStub();
        String payload = """
                {
                  "estudianteId": "%s",
                  "mensaje": "Recordatorio propio",
                  "fechaProgramada": "2027-04-01T10:00:00"
                }
                """.formatted(propietarioId);

        mockMvc.perform(post("/api/v1/notificaciones")
                        .requestAttr(AutorizacionRequestHelper.ATTR_ESTUDIANTE_ID, propietarioId)
                        .requestAttr(AutorizacionRequestHelper.ATTR_ROL, "ESTUDIANTE")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estudianteId", is(propietarioId.toString())));

        UUID id = appService.listarPorEstudiante(propietarioId).get(0).getId();

        mockMvc.perform(get("/api/v1/notificaciones")
                        .param("estudianteId", propietarioId.toString())
                        .requestAttr(AutorizacionRequestHelper.ATTR_ESTUDIANTE_ID, propietarioId)
                        .requestAttr(AutorizacionRequestHelper.ATTR_ROL, "ESTUDIANTE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(patch("/api/v1/notificaciones/{id}/desactivar", id)
                        .requestAttr(AutorizacionRequestHelper.ATTR_ESTUDIANTE_ID, propietarioId)
                        .requestAttr(AutorizacionRequestHelper.ATTR_ROL, "ESTUDIANTE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activo", is(false)));

        mockMvc.perform(delete("/api/v1/notificaciones/{id}", id)
                        .requestAttr(AutorizacionRequestHelper.ATTR_ESTUDIANTE_ID, propietarioId)
                        .requestAttr(AutorizacionRequestHelper.ATTR_ROL, "ESTUDIANTE"))
                .andExpect(status().isNoContent());
    }
}
