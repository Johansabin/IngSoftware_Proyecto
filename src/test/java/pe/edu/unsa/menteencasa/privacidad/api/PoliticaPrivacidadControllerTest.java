package pe.edu.unsa.menteencasa.privacidad.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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

import pe.edu.unsa.menteencasa.comun.AutorizacionRequestHelper;
import pe.edu.unsa.menteencasa.privacidad.application.PoliticaPrivacidadAppService;
import pe.edu.unsa.menteencasa.privacidad.domain.Consentimiento;
import pe.edu.unsa.menteencasa.privacidad.domain.PoliticaPrivacidad;

@WebMvcTest(PoliticaPrivacidadController.class)
class PoliticaPrivacidadControllerTest {

    @SpringBootApplication
    static class TestConfig {}

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PoliticaPrivacidadAppService appService;

    @Test
    @DisplayName("GET politica-vigente: devuelve 200 sin exponer los consentimientos")
    void politicaVigente_existe_devuelve200SinConsentimientos() throws Exception {
        // Arrange
        PoliticaPrivacidad politica = new PoliticaPrivacidad("1.0", "Tratamiento de datos emocionales");
        politica.agregarConsentimiento(new Consentimiento(UUID.randomUUID(), true));
        when(appService.obtenerPoliticaVigente()).thenReturn(politica);

        // Act & Assert
        mockMvc.perform(get("/api/v1/privacidad/politica-vigente"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.version").value("1.0"))
                .andExpect(jsonPath("$.contenido").value("Tratamiento de datos emocionales"))
                .andExpect(jsonPath("$.consentimientos").doesNotExist());
    }

    @Test
    @DisplayName("POST consentimientos: registra una aceptacion y devuelve 201")
    void registrarConsentimiento_aceptado_devuelve201() throws Exception {
        // Arrange
        UUID estudianteId = UUID.randomUUID();

        // Act
        mockMvc.perform(post("/api/v1/privacidad/consentimientos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estudianteId\":\"" + estudianteId + "\",\"aceptado\":true}"))
                .andExpect(status().isCreated());

        // Assert
        ArgumentCaptor<Consentimiento> captor = ArgumentCaptor.forClass(Consentimiento.class);
        verify(appService).registrarConsentimiento(eq(estudianteId), captor.capture());
        assertEquals(estudianteId, captor.getValue().getEstudianteId());
        assertTrue(captor.getValue().isAceptado());
    }

    @Test
    @DisplayName("POST consentimientos: registra un rechazo y devuelve 201")
    void registrarConsentimiento_rechazado_devuelve201() throws Exception {
        // Arrange
        UUID estudianteId = UUID.randomUUID();

        // Act
        mockMvc.perform(post("/api/v1/privacidad/consentimientos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estudianteId\":\"" + estudianteId + "\",\"aceptado\":false}"))
                .andExpect(status().isCreated());

        // Assert
        ArgumentCaptor<Consentimiento> captor = ArgumentCaptor.forClass(Consentimiento.class);
        verify(appService).registrarConsentimiento(eq(estudianteId), captor.capture());
        assertFalse(captor.getValue().isAceptado());
    }

    @Test
    @DisplayName("POST consentimientos: devuelve 403 si estudiante autenticado intenta registrar consentimiento ajeno")
    void registrarConsentimiento_estudianteAjeno_devuelve403SinMutar() throws Exception {
        UUID estudianteAutenticado = UUID.randomUUID();
        UUID estudianteObjetivo = UUID.randomUUID();

        mockMvc.perform(post("/api/v1/privacidad/consentimientos")
                        .requestAttr(AutorizacionRequestHelper.ATTR_ESTUDIANTE_ID, estudianteAutenticado)
                        .requestAttr(AutorizacionRequestHelper.ATTR_ROL, "ESTUDIANTE")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estudianteId\":\"" + estudianteObjetivo + "\",\"aceptado\":true}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("ACCESO_DENEGADO"))
                .andExpect(jsonPath("$.mensaje").isNotEmpty());

        verifyNoInteractions(appService);
    }

    @Test
    @DisplayName("POST consentimientos: devuelve 201 si el estudiante autenticado coincide con el propietario")
    void registrarConsentimiento_propietarioCoincide_devuelve201() throws Exception {
        UUID estudianteId = UUID.randomUUID();

        mockMvc.perform(post("/api/v1/privacidad/consentimientos")
                        .requestAttr(AutorizacionRequestHelper.ATTR_ESTUDIANTE_ID, estudianteId)
                        .requestAttr(AutorizacionRequestHelper.ATTR_ROL, "ESTUDIANTE")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estudianteId\":\"" + estudianteId + "\",\"aceptado\":true}"))
                .andExpect(status().isCreated());

        verify(appService).registrarConsentimiento(eq(estudianteId), any(Consentimiento.class));
    }

    @Test
    @DisplayName("GET politica-vigente: sigue accesible para cualquier usuario autenticado")
    void politicaVigente_conUsuarioAutenticado_devuelve200() throws Exception {
        PoliticaPrivacidad politica = new PoliticaPrivacidad("1.0", "Tratamiento de datos emocionales");
        when(appService.obtenerPoliticaVigente()).thenReturn(politica);

        mockMvc.perform(get("/api/v1/privacidad/politica-vigente")
                        .requestAttr(AutorizacionRequestHelper.ATTR_ESTUDIANTE_ID, UUID.randomUUID())
                        .requestAttr(AutorizacionRequestHelper.ATTR_ROL, "ESTUDIANTE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.version").value("1.0"));
    }
}