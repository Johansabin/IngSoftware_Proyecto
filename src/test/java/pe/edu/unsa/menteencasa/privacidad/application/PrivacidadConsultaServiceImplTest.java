package pe.edu.unsa.menteencasa.privacidad.application;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.edu.unsa.menteencasa.privacidad.domain.Consentimiento;
import pe.edu.unsa.menteencasa.privacidad.domain.PoliticaPrivacidad;
import pe.edu.unsa.menteencasa.privacidad.domain.PoliticaPrivacidadRepository;

@ExtendWith(MockitoExtension.class)
class PrivacidadConsultaServiceImplTest {

    @Mock
    private PoliticaPrivacidadRepository repositorioMock;

    private PrivacidadConsultaServiceImpl consultaService;
    private PoliticaPrivacidad politicaVigente;
    private UUID estudianteId;

    @BeforeEach
    void setUp() {
        consultaService = new PrivacidadConsultaServiceImpl(repositorioMock);
        politicaVigente = new PoliticaPrivacidad("1.0", "Tratamiento de datos emocionales");
        estudianteId = UUID.randomUUID();
    }

    @Test
    @DisplayName("constructor: rechaza repositorio nulo")
    void constructor_repositorioNulo_lanzaExcepcion() {
        assertThrows(NullPointerException.class, () -> new PrivacidadConsultaServiceImpl(null));
    }

    @Test
    @DisplayName("tieneConsentimientoVigente: devuelve false si estudianteId es null sin consultar repositorio")
    void tieneConsentimientoVigente_estudianteNulo_devuelveFalse() {
        assertFalse(consultaService.tieneConsentimientoVigente(null));
        verifyNoInteractions(repositorioMock);
    }

    @Test
    @DisplayName("tieneConsentimientoVigente: devuelve false sin excepcion cuando no hay politica vigente")
    void tieneConsentimientoVigente_sinPoliticaVigente_devuelveFalse() {
        when(repositorioMock.buscarVigente()).thenReturn(Optional.empty());

        assertFalse(consultaService.tieneConsentimientoVigente(estudianteId));
    }

    @Test
    @DisplayName("tieneConsentimientoVigente: devuelve false si el estudiante no registro consentimiento")
    void tieneConsentimientoVigente_estudianteSinConsentimiento_devuelveFalse() {
        when(repositorioMock.buscarVigente()).thenReturn(Optional.of(politicaVigente));

        assertFalse(consultaService.tieneConsentimientoVigente(estudianteId));
    }

    @Test
    @DisplayName("tieneConsentimientoVigente: devuelve true si el estudiante acepto la politica vigente")
    void tieneConsentimientoVigente_estudianteAcepto_devuelveTrue() {
        politicaVigente.agregarConsentimiento(new Consentimiento(estudianteId, true));
        when(repositorioMock.buscarVigente()).thenReturn(Optional.of(politicaVigente));

        assertTrue(consultaService.tieneConsentimientoVigente(estudianteId));
    }

    @Test
    @DisplayName("tieneConsentimientoVigente: devuelve false si el ultimo consentimiento del estudiante fue rechazo")
    void tieneConsentimientoVigente_ultimoConsentimientoRechazo_devuelveFalse() {
        politicaVigente.agregarConsentimiento(new Consentimiento(estudianteId, true));
        politicaVigente.agregarConsentimiento(new Consentimiento(estudianteId, false));
        when(repositorioMock.buscarVigente()).thenReturn(Optional.of(politicaVigente));

        assertFalse(consultaService.tieneConsentimientoVigente(estudianteId));
    }
}
