package pe.edu.unsa.menteencasa.privacidad.api;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import pe.edu.unsa.menteencasa.privacidad.application.PoliticaPrivacidadAppService;
import pe.edu.unsa.menteencasa.privacidad.application.PoliticaPrivacidadNotFoundException;

@WebMvcTest(PoliticaPrivacidadController.class)
class PoliticaPrivacidadControllerErroresTest {

    @SpringBootApplication
    static class TestConfig {}

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PoliticaPrivacidadAppService appService;

    @Test
    @DisplayName("GET politica-vigente: devuelve 404 si no hay politica vigente")
    void politicaVigente_noExiste_devuelve404() throws Exception {
        // Arrange
        when(appService.obtenerPoliticaVigente()).thenThrow(new PoliticaPrivacidadNotFoundException());

        // Act & Assert
        mockMvc.perform(get("/api/privacidad/politica-vigente"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("POST consentimientos: devuelve 400 si falta el id del estudiante")
    void registrarConsentimiento_sinEstudiante_devuelve400() throws Exception {
        // Act & Assert
        mockMvc.perform(post("/api/privacidad/consentimientos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"aceptado\":true}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("El id del estudiante es obligatorio"));
        verifyNoInteractions(appService);
    }
}