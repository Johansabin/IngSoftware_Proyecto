package pe.edu.unsa.menteencasa.recomendaciones.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;

import pe.edu.unsa.menteencasa.comun.DatosAuditoria;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class RecomendacionTest {

    @Test
    @DisplayName("Rechaza un titulo vacio lanzando excepcion de dominio")
    void rechazaTituloVacio() {
        assertThrows(RecomendacionInvalidaException.class,
                () -> new Recomendacion("  ", "contenido", "CONSEJO"));
    }

    @Test
    @DisplayName("Rechaza un contenido nulo lanzando excepcion de dominio")
    void rechazaContenidoNulo() {
        assertThrows(RecomendacionInvalidaException.class,
                () -> new Recomendacion("Titulo", null, "CONSEJO"));
    }

    @Test
    @DisplayName("esDelTipo compara sin distinguir mayusculas")
    void comparaTipoSinDistinguirMayusculas() {
        Recomendacion recomendacion = new Recomendacion("Caminata", "15 minutos", "ACTIVIDAD");

        assertTrue(recomendacion.esDelTipo("actividad"));
        assertFalse(recomendacion.esDelTipo("CONSEJO"));
    }

    @Test
    @DisplayName("actualizarContenido reemplaza titulo y contenido validos")
    void actualizaContenidoValido() {
        Recomendacion recomendacion = new Recomendacion("Viejo", "Texto viejo", "CONSEJO");

        recomendacion.actualizarContenido("Nuevo", "Texto nuevo");

        assertEquals("Nuevo", recomendacion.getTitulo());
        assertEquals("Texto nuevo", recomendacion.getContenido());
    }

    @Test
    @DisplayName("actualizarContenido rechaza valores invalidos")
    void rechazaActualizacionInvalida() {
        Recomendacion recomendacion = new Recomendacion("Titulo", "Contenido", "CONSEJO");

        assertThrows(RecomendacionInvalidaException.class,
                () -> recomendacion.actualizarContenido("   ", "Texto"));
    }

    @Test
    @DisplayName("actualizarContenido renueva la auditoria y conserva la fecha de creacion")
    void actualizaLaAuditoria() {
        // Arrange
        Recomendacion recomendacion = new Recomendacion("Viejo", "Texto viejo", "CONSEJO");
        DatosAuditoria antes = recomendacion.getAuditoria();

        // Act
        recomendacion.actualizarContenido("Nuevo", "Texto nuevo");

        // Assert
        DatosAuditoria despues = recomendacion.getAuditoria();
        assertNotSame(antes, despues);
        assertEquals(antes.getCreadoEn(), despues.getCreadoEn());
        assertFalse(despues.getActualizadoEn().isBefore(antes.getActualizadoEn()));
    }

    @Test
    @DisplayName("actualizarContenido con datos invalidos no toca la auditoria")
    void actualizacionInvalidaNoTocaLaAuditoria() {
        // Arrange
        Recomendacion recomendacion = new Recomendacion("Titulo", "Contenido", "CONSEJO");
        DatosAuditoria antes = recomendacion.getAuditoria();

        // Act & Assert
        assertThrows(RecomendacionInvalidaException.class,
            () -> recomendacion.actualizarContenido("   ", "Texto"));
        assertSame(antes, recomendacion.getAuditoria());
    }
}
