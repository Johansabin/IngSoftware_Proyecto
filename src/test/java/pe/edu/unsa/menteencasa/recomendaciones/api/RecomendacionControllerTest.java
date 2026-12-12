package pe.edu.unsa.menteencasa.recomendaciones.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import pe.edu.unsa.menteencasa.recomendaciones.application.CrearRecomendacionRequest;
import pe.edu.unsa.menteencasa.recomendaciones.application.RecomendacionAppService;
import pe.edu.unsa.menteencasa.recomendaciones.domain.Recomendacion;
import pe.edu.unsa.menteencasa.recomendaciones.domain.RecomendacionFactory;

@WebMvcTest(RecomendacionController.class)
class RecomendacionControllerTest {

    @SpringBootApplication
    static class TestConfig {}

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RecomendacionAppService appService;

    @Test
    @DisplayName("POST: crea la recomendacion y devuelve 201 con su contenido")
    void crear_datosValidos_devuelve201() throws Exception {
        // Arrange
        Recomendacion creada = RecomendacionFactory.crearActividad("Caminata", "15 minutos");
        when(appService.crearRecomendacion(any(CrearRecomendacionRequest.class))).thenReturn(creada.getId());
        when(appService.obtenerRecomendacion(creada.getId())).thenReturn(creada);

        // Act & Assert
        mockMvc.perform(post("/api/v1/recomendaciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"Caminata\",\"contenido\":\"15 minutos\",\"tipo\":\"ACTIVIDAD\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(creada.getId().toString()))
                .andExpect(jsonPath("$.titulo").value("Caminata"))
                .andExpect(jsonPath("$.tipo").value("ACTIVIDAD"));

        // El JSON recibido llego completo al servicio de aplicacion
        ArgumentCaptor<CrearRecomendacionRequest> captor = ArgumentCaptor.forClass(CrearRecomendacionRequest.class);
        verify(appService).crearRecomendacion(captor.capture());
        assertEquals("Caminata", captor.getValue().getTitulo());
        assertEquals("15 minutos", captor.getValue().getContenido());
        assertEquals("ACTIVIDAD", captor.getValue().getTipo());
    }

    @Test
    @DisplayName("GET /{id}: devuelve 200 con la recomendacion")
    void obtener_existe_devuelve200() throws Exception {
        // Arrange
        Recomendacion consejo = RecomendacionFactory.crearConsejo("Diario", "Escribe 10 minutos");
        when(appService.obtenerRecomendacion(consejo.getId())).thenReturn(consejo);

        // Act & Assert
        mockMvc.perform(get("/api/v1/recomendaciones/{id}", consejo.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Diario"))
                .andExpect(jsonPath("$.contenido").value("Escribe 10 minutos"));
    }

    @Test
    @DisplayName("GET sin tipo: lista todas las recomendaciones")
    void listar_sinTipo_devuelveTodas() throws Exception {
        // Arrange
        when(appService.listarRecomendaciones()).thenReturn(List.of(
                RecomendacionFactory.crearConsejo("Diario", "10 minutos"),
                RecomendacionFactory.crearActividad("Caminata", "15 minutos")));

        // Act & Assert
        mockMvc.perform(get("/api/v1/recomendaciones"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
        verify(appService, never()).buscarPorTipo(any());
    }

    @Test
    @DisplayName("GET con tipo: filtra por tipo")
    void listar_conTipo_filtraPorTipo() throws Exception {
        // Arrange
        when(appService.buscarPorTipo("CONSEJO"))
                .thenReturn(List.of(RecomendacionFactory.crearConsejo("Diario", "10 minutos")));

        // Act & Assert
        mockMvc.perform(get("/api/v1/recomendaciones").param("tipo", "CONSEJO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].tipo").value("CONSEJO"));
        verify(appService, never()).listarRecomendaciones();
    }

    @Test
    @DisplayName("GET /actividades: devuelve las actividades sugeridas")
    void listarActividades_devuelveLasSugeridas() throws Exception {
        // Arrange
        when(appService.listarActividadesSugeridas())
                .thenReturn(List.of(RecomendacionFactory.crearActividad("Caminata", "15 minutos")));

        // Act & Assert
        mockMvc.perform(get("/api/v1/recomendaciones/actividades"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].titulo").value("Caminata"));
    }

    @Test
    @DisplayName("GET /titulos: devuelve los titulos del tipo pedido")
    void listarTitulos_devuelveTitulosPorTipo() throws Exception {
        // Arrange
        when(appService.listarTitulosPorTipo("CONSEJO")).thenReturn(List.of("DIARIO", "RESPIRACION"));

        // Act & Assert
        mockMvc.perform(get("/api/v1/recomendaciones/titulos").param("tipo", "CONSEJO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value("DIARIO"))
                .andExpect(jsonPath("$[1]").value("RESPIRACION"));
    }

    @Test
    @DisplayName("DELETE /{id}: devuelve 204 y elimina la recomendacion")
    void eliminar_devuelve204() throws Exception {
        // Arrange
        UUID id = UUID.randomUUID();

        // Act & Assert
        mockMvc.perform(delete("/api/v1/recomendaciones/{id}", id))
                .andExpect(status().isNoContent());
        verify(appService).eliminarRecomendacion(id);
    }
}