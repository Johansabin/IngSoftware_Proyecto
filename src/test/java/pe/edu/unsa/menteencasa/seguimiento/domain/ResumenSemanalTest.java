package pe.edu.unsa.menteencasa.seguimiento.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class ResumenSemanalTest {

    private static final LocalDate LUNES = LocalDate.of(2026, 11, 2);

    @Test
    void promedioNegativo_lanzaExcepcion() {
        // Arrange & Act & Assert
        assertThrows(IllegalArgumentException.class, () -> new ResumenSemanal(-1, 0, LUNES));
    }

    @Test
    void diasDePazNegativos_lanzaExcepcion() {
        // Arrange & Act & Assert
        assertThrows(IllegalArgumentException.class, () -> new ResumenSemanal(1, -1, LUNES));
    }

    @Test
    void semanaNula_lanzaExcepcion() {
        // Arrange & Act & Assert
        assertThrows(NullPointerException.class, () -> new ResumenSemanal(1, 1, null));
    }

    @Test
    void igualdadPorTodosLosAtributosDelValueObject() {
        // Arrange
        ResumenSemanal a = new ResumenSemanal(2.5, 3, LUNES);
        ResumenSemanal igual = new ResumenSemanal(2.5, 3, LUNES);
        ResumenSemanal distintoPromedio = new ResumenSemanal(9.0, 3, LUNES);
        ResumenSemanal distintosDias = new ResumenSemanal(2.5, 5, LUNES);
        ResumenSemanal distintaSemana = new ResumenSemanal(2.5, 3, LUNES.plusWeeks(1));

        // Act & Assert
        assertEquals(a, igual);
        assertEquals(a.hashCode(), igual.hashCode());
        assertNotEquals(a, distintoPromedio);
        assertNotEquals(a, distintosDias);
        assertNotEquals(a, distintaSemana);
    }
}
