package pe.edu.unsa.menteencasa.recomendaciones.api;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import pe.edu.unsa.menteencasa.recomendaciones.application.CrearRecomendacionRequest;
import pe.edu.unsa.menteencasa.recomendaciones.application.RecomendacionAppService;
import pe.edu.unsa.menteencasa.recomendaciones.application.RecomendacionNotFoundException;
import pe.edu.unsa.menteencasa.recomendaciones.domain.RecomendacionInvalidaException;

@WebMvcTest(RecomendacionController.class)
class RecomendacionControllerErroresTest {

    @SpringBootApplication
    static class TestConfig {}

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RecomendacionAppService appService;

    @Test
    @DisplayName("GET /{id}: devuelve 404 si la recomendacion no existe")
    void obtener_noExiste_devuelve404() throws Exception {
        // Arrange
        UUID id = UUID.randomUUID();
        when(appService.obtenerRecomendacion(id)).thenThrow(new RecomendacionNotFoundException(id));

        // Act & Assert
        mockMvc.perform(get("/api/v1/recomendaciones/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("No existe una recomendacion con id " + id));
    }

    @Test
    @DisplayName("POST: devuelve 400 si los datos violan una invariante del dominio")
    void crear_datosInvalidos_devuelve400() throws Exception {
        // Arrange
        when(appService.crearRecomendacion(any(CrearRecomendacionRequest.class)))
                .thenThrow(new RecomendacionInvalidaException("El titulo de la recomendacion no puede estar vacio"));

        // Act & Assert
        mockMvc.perform(post("/api/v1/recomendaciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"\",\"contenido\":\"x\",\"tipo\":\"CONSEJO\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("El titulo de la recomendacion no puede estar vacio"));
    }
}