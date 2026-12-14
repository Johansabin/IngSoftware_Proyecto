package pe.edu.unsa.menteencasa.seguimiento.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import pe.edu.unsa.menteencasa.comun.AutorizacionRequestHelper;
import pe.edu.unsa.menteencasa.seguimiento.application.BitacoraEmocionalAppService;
import pe.edu.unsa.menteencasa.seguimiento.application.BitacoraNotFoundException;
import pe.edu.unsa.menteencasa.seguimiento.domain.AnalisisEmocionalService;
import pe.edu.unsa.menteencasa.seguimiento.domain.BitacoraEmocionalRepository;

class BitacoraEmocionalControllerTest {

    // 2026-11-02 es lunes
    private static final LocalDate LUNES = LocalDate.of(2026, 11, 2);
    private static final String BASE_URL = "/api/v1/seguimiento";

    private BitacoraEmocionalController controller;
    private MockMvc mockMvc;
    private UUID estudianteId;

    @BeforeEach
    void setUp() {
        SeguimientoConfiguration config = new SeguimientoConfiguration();
        BitacoraEmocionalRepository repository = config.bitacoraEmocionalRepository();
        AnalisisEmocionalService analisisService = config.analisisEmocionalService();
        BitacoraEmocionalAppService appService = config.bitacoraEmocionalAppService(repository, analisisService);
        controller = new BitacoraEmocionalController(appService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
        estudianteId = UUID.randomUUID();
    }

    private static RegistrarEmocionHttpRequest crearRequest(
            LocalDate fecha, String tipo, int valorEscala, String descripcion) {
        RegistrarEmocionHttpRequest req = new RegistrarEmocionHttpRequest();
        req.setFecha(fecha);
        req.setTipo(tipo);
        req.setValorEscala(valorEscala);
        req.setDescripcion(descripcion);
        return req;
    }

    @Test
    @DisplayName("constructor: rechaza servicio de aplicacion nulo")
    void constructor_servicioNulo_lanzaExcepcion() {
        assertThrows(NullPointerException.class, () -> new BitacoraEmocionalController(null));
    }

    @Test
    @DisplayName("registrarEmocion y obtenerHistorial: flujo completo con DTOs HTTP")
    void registrarEmocionYObtenerHistorial_flujoCompleto() {
        // Arrange
        RegistrarEmocionHttpRequest estres = crearRequest(LUNES, " Estres ", 8, "Parciales");
        RegistrarEmocionHttpRequest calma = crearRequest(LUNES.plusDays(1), "Calma", 2, "Descanso");

        // Act
        EmocionResponse creada = controller.registrarEmocion(estudianteId, estres);
        controller.registrarEmocion(estudianteId, calma);
        List<EmocionResponse> historial = controller.obtenerHistorial(estudianteId, null, null);

        // Assert
        assertNotNull(creada.id());
        assertEquals("estres", creada.tipo());
        assertEquals("ALTO", creada.categoria());
        assertTrue(creada.indicaEstres());

        assertEquals(2, historial.size());
        EmocionResponse primera = historial.get(0);
        assertEquals(creada.id(), primera.id());
        assertEquals(LUNES, primera.fecha());
        assertEquals(8, primera.valorEscala());
        assertEquals("Parciales", primera.descripcion());

        EmocionResponse segunda = historial.get(1);
        assertEquals("calma", segunda.tipo());
        assertEquals("BAJO", segunda.categoria());
        assertFalse(segunda.indicaEstres());
    }

    @Test
    @DisplayName("obtenerHistorial: filtra por rango cuando se envian desde y hasta")
    void obtenerHistorial_conRangoFechas_devuelveSoloLosDelRango() {
        // Arrange
        controller.registrarEmocion(estudianteId, crearRequest(LUNES.minusDays(5), "estres", 9, null));
        controller.registrarEmocion(estudianteId, crearRequest(LUNES, "calma", 3, null));
        controller.registrarEmocion(estudianteId, crearRequest(LUNES.plusDays(2), "alegria", 2, null));

        // Act
        List<EmocionResponse> filtrado = controller.obtenerHistorial(estudianteId, LUNES, LUNES.plusDays(6));

        // Assert
        assertEquals(2, filtrado.size());
    }

    @Test
    @DisplayName("obtenerHistorial: rechaza rango incompleto (solo desde o solo hasta)")
    void obtenerHistorial_rangoIncompleto_lanzaExcepcion() {
        assertThrows(IllegalArgumentException.class,
                () -> controller.obtenerHistorial(estudianteId, LUNES, null));
        assertThrows(IllegalArgumentException.class,
                () -> controller.obtenerHistorial(estudianteId, null, LUNES));
    }

    @Test
    @DisplayName("obtenerResumenSemanal: devuelve ResumenSemanalResponse calculado")
    void obtenerResumenSemanal_conRegistros_devuelveResumen() {
        // Arrange
        controller.registrarEmocion(estudianteId, crearRequest(LUNES, "estres", 8, null));
        controller.registrarEmocion(estudianteId, crearRequest(LUNES.plusDays(1), "calma", 2, null));

        // Act
        ResumenSemanalResponse resumen = controller.obtenerResumenSemanal(estudianteId, LUNES.plusDays(3));

        // Assert
        assertEquals(LUNES, resumen.semanaInicio());
        assertEquals(5.0, resumen.promedioEstres(), 0.0001);
        assertEquals(1, resumen.diasDePaz());
    }

    @Test
    @DisplayName("detectarPatronesDeEstres: devuelve patrones cuando existen >= 3 registros de estres")
    void detectarPatronesDeEstres_conPatronSostenido_devuelveTipos() {
        // Arrange
        controller.registrarEmocion(estudianteId, crearRequest(LUNES, "estres", 8, null));
        controller.registrarEmocion(estudianteId, crearRequest(LUNES.plusDays(1), "Estres", 9, null));
        controller.registrarEmocion(estudianteId, crearRequest(LUNES.plusDays(2), "ESTRES", 10, null));

        // Act
        List<String> patrones = controller.detectarPatronesDeEstres(estudianteId);

        // Assert
        assertEquals(List.of("estres"), patrones);
    }

    @Test
    @DisplayName("registrarEmocion: rechaza payload nulo")
    void registrarEmocion_requestNulo_lanzaExcepcion() {
        assertThrows(NullPointerException.class, () -> controller.registrarEmocion(estudianteId, null));
    }

    @Test
    @DisplayName("resumen y patrones: lanzan BitacoraNotFoundException si el estudiante no tiene bitacora")
    void consultasSinBitacora_lanzanNotFound() {
        assertThrows(BitacoraNotFoundException.class,
                () -> controller.obtenerResumenSemanal(estudianteId, LUNES));
        assertThrows(BitacoraNotFoundException.class,
                () -> controller.detectarPatronesDeEstres(estudianteId));
    }

    @Test
    @DisplayName("HTTP /api/v1/seguimiento: registra emocion y consulta resumen semanal en JSON")
    void httpEndpointsV1_registroYResumenSemanalJson() throws Exception {
        String payloadEstres = """
                {
                  "fecha": "2026-11-02",
                  "tipo": "Estres",
                  "valorEscala": 8,
                  "descripcion": "Carga academica"
                }
                """;
        String payloadCalma = """
                {
                  "fecha": "2026-11-03",
                  "tipo": "Calma",
                  "valorEscala": 2,
                  "descripcion": "Descanso"
                }
                """;

        mockMvc.perform(post(BASE_URL + "/{estudianteId}/emociones", estudianteId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payloadEstres))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.tipo").value("estres"))
                .andExpect(jsonPath("$.valorEscala").value(8))
                .andExpect(jsonPath("$.categoria").value("ALTO"))
                .andExpect(jsonPath("$.indicaEstres").value(true));

        mockMvc.perform(post(BASE_URL + "/{estudianteId}/emociones", estudianteId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payloadCalma))
                .andExpect(status().isCreated());

        mockMvc.perform(get(BASE_URL + "/{estudianteId}/resumen-semanal", estudianteId)
                        .param("semana", "2026-11-04"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.promedioEstres").value(5.0))
                .andExpect(jsonPath("$.diasDePaz").value(1));

        mockMvc.perform(get(BASE_URL + "/{estudianteId}/historial", estudianteId)
                        .param("desde", "2026-11-02")
                        .param("hasta", "2026-11-03"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    @DisplayName("HTTP /api/v1/seguimiento: devuelve 404 JSON si no existe bitacora y 400 JSON ante escala invalida")
    void httpEndpointsV1_manejoErrores404Y400Json() throws Exception {
        mockMvc.perform(get(BASE_URL + "/{estudianteId}/resumen-semanal", estudianteId)
                        .param("semana", "2026-11-02"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value("BITACORA_NO_ENCONTRADA"));

        String payloadInvalido = """
                {
                  "fecha": "2026-11-02",
                  "tipo": "estres",
                  "valorEscala": 15,
                  "descripcion": "Fuera de rango"
                }
                """;

        mockMvc.perform(post(BASE_URL + "/{estudianteId}/emociones", estudianteId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payloadInvalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("SOLICITUD_INVALIDA"));
    }

    @Test
    @DisplayName("HTTP /api/v1/seguimiento: devuelve 403 en los 4 endpoints si el estudiante autenticado es ajeno sin mutar datos")
    void httpEndpointsV1_estudianteAjeno_devuelve403SinMutar() throws Exception {
        UUID otroEstudianteId = UUID.randomUUID();
        String payload = """
                {
                  "fecha": "2026-11-02",
                  "tipo": "estres",
                  "valorEscala": 8,
                  "descripcion": "Intento ajeno"
                }
                """;

        mockMvc.perform(post(BASE_URL + "/{estudianteId}/emociones", estudianteId)
                        .requestAttr(AutorizacionRequestHelper.ATTR_ESTUDIANTE_ID, otroEstudianteId)
                        .requestAttr(AutorizacionRequestHelper.ATTR_ROL, "ESTUDIANTE")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value("ACCESO_DENEGADO"))
                .andExpect(jsonPath("$.mensaje").isNotEmpty());

        assertTrue(controller.obtenerHistorial(estudianteId, null, null).isEmpty());

        mockMvc.perform(get(BASE_URL + "/{estudianteId}/historial", estudianteId)
                        .requestAttr(AutorizacionRequestHelper.ATTR_ESTUDIANTE_ID, otroEstudianteId)
                        .requestAttr(AutorizacionRequestHelper.ATTR_ROL, "ESTUDIANTE"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value("ACCESO_DENEGADO"));

        mockMvc.perform(get(BASE_URL + "/{estudianteId}/resumen-semanal", estudianteId)
                        .param("semana", "2026-11-02")
                        .requestAttr(AutorizacionRequestHelper.ATTR_ESTUDIANTE_ID, otroEstudianteId)
                        .requestAttr(AutorizacionRequestHelper.ATTR_ROL, "ESTUDIANTE"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value("ACCESO_DENEGADO"));

        mockMvc.perform(get(BASE_URL + "/{estudianteId}/patrones-estres", estudianteId)
                        .requestAttr(AutorizacionRequestHelper.ATTR_ESTUDIANTE_ID, otroEstudianteId)
                        .requestAttr(AutorizacionRequestHelper.ATTR_ROL, "ESTUDIANTE"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value("ACCESO_DENEGADO"));
    }

    @Test
    @DisplayName("HTTP /api/v1/seguimiento: permite los 4 endpoints cuando el estudiante autenticado coincide con el propietario")
    void httpEndpointsV1_propietarioCoincide_devuelve200Y201() throws Exception {
        String payload = """
                {
                  "fecha": "2026-11-02",
                  "tipo": "estres",
                  "valorEscala": 8,
                  "descripcion": "Carga academica"
                }
                """;

        mockMvc.perform(post(BASE_URL + "/{estudianteId}/emociones", estudianteId)
                        .requestAttr(AutorizacionRequestHelper.ATTR_ESTUDIANTE_ID, estudianteId)
                        .requestAttr(AutorizacionRequestHelper.ATTR_ROL, "ESTUDIANTE")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tipo").value("estres"));

        mockMvc.perform(get(BASE_URL + "/{estudianteId}/historial", estudianteId)
                        .requestAttr(AutorizacionRequestHelper.ATTR_ESTUDIANTE_ID, estudianteId)
                        .requestAttr(AutorizacionRequestHelper.ATTR_ROL, "ESTUDIANTE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(get(BASE_URL + "/{estudianteId}/resumen-semanal", estudianteId)
                        .param("semana", "2026-11-02")
                        .requestAttr(AutorizacionRequestHelper.ATTR_ESTUDIANTE_ID, estudianteId)
                        .requestAttr(AutorizacionRequestHelper.ATTR_ROL, "ESTUDIANTE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.promedioEstres").value(8.0));

        mockMvc.perform(get(BASE_URL + "/{estudianteId}/patrones-estres", estudianteId)
                        .requestAttr(AutorizacionRequestHelper.ATTR_ESTUDIANTE_ID, estudianteId)
                        .requestAttr(AutorizacionRequestHelper.ATTR_ROL, "ESTUDIANTE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }
}
