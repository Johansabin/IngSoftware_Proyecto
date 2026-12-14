package pe.edu.unsa.menteencasa.autenticacion.domain;

import org.junit.jupiter.api.Test;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;

class SesionYCredencialesTest {
    @Test
    void credencialesOcultanContrasenaEnToString() {
        CredencialesInstitucionales creds = new CredencialesInstitucionales("20214567", "Secreta123*");
        assertTrue(creds.esCodigoValido());
        assertFalse(creds.toString().contains("Secreta123*"));
        CredencialesInstitucionales invalidas = new CredencialesInstitucionales("123", "Secreta123*");
        assertThrows(IllegalArgumentException.class, invalidas::validarFormato);
    }

    @Test
    void sesionUsaDatosAuditoriaCompartido() {
        Clock c1 = Clock.fixed(Instant.parse("2026-12-13T15:00:00Z"), ZoneOffset.UTC);
        Clock c2 = Clock.fixed(Instant.parse("2026-12-13T16:00:00Z"), ZoneOffset.UTC);
        Sesion s = new Sesion("20214567", "127.0.0.1", c1);
        assertTrue(s.isActiva());
        assertNotNull(s.getEstudianteId());
        s.desactivar(c2);
        assertFalse(s.isActiva());
        assertEquals(s.getFechaFin(), s.getAuditoria().getActualizadoEn());
    }
}
