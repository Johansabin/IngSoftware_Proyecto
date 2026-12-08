package pe.edu.unsa.menteencasa.seguimiento.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pe.edu.unsa.menteencasa.seguimiento.application.BitacoraEmocionalAppService;
import pe.edu.unsa.menteencasa.seguimiento.application.BitacoraNotFoundException;
import pe.edu.unsa.menteencasa.seguimiento.domain.AnalisisEmocionalService;
import pe.edu.unsa.menteencasa.seguimiento.domain.BitacoraEmocionalRepository;

class BitacoraEmocionalControllerTest {

    // 2026-11-02 es lunes
    private static final LocalDate LUNES = LocalDate.of(2026, 11, 2);

    private BitacoraEmocionalController controller;
    private UUID estudianteId;

    @BeforeEach
    void setUp() {
        SeguimientoConfiguration config = new SeguimientoConfiguration();
        BitacoraEmocionalRepository repository = config.bitacoraEmocionalRepository();
        AnalisisEmocionalService analisisService = config.analisisEmocionalService();
        BitacoraEmocionalAppService appService = config.bitacoraEmocionalAppService(repository, analisisService);
        controller = new BitacoraEmocionalController(appService);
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
        controller.registrarEmocion(estudianteId, estres);
        controller.registrarEmocion(estudianteId, calma);
        List<EmocionResponse> historial = controller.obtenerHistorial(estudianteId, null, null);

        // Assert
        assertEquals(2, historial.size());
        EmocionResponse primera = historial.get(0);
        assertNotNull(primera.id());
        assertEquals(LUNES, primera.fecha());
        assertEquals("estres", primera.tipo());
        assertEquals(8, primera.valorEscala());
        assertEquals("ALTO", primera.categoria());
        assertEquals("Parciales", primera.descripcion());
        assertTrue(primera.indicaEstres());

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
}
