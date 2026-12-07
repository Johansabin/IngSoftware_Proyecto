package pe.edu.unsa.menteencasa.comun;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DatosAuditoriaTest {

    @Test
    void constructorPorDefectoInicializaFechas() {
        DatosAuditoria auditoria = new DatosAuditoria();

        assertNotNull(auditoria.getCreadoEn());
        assertNotNull(auditoria.getActualizadoEn());
        assertEquals(auditoria.getCreadoEn(), auditoria.getActualizadoEn());
    }

    @Test
    void constructorConClockUsaZonaHorariaExplicita() {
        Instant instanteFijo = Instant.parse("2026-11-18T15:30:00Z");
        Clock clockFijo = Clock.fixed(instanteFijo, ZoneOffset.UTC);

        DatosAuditoria auditoria = new DatosAuditoria(clockFijo);

        LocalDateTime esperado = LocalDateTime.of(2026, 11, 18, 15, 30, 0);
        assertEquals(esperado, auditoria.getCreadoEn());
        assertEquals(esperado, auditoria.getActualizadoEn());
    }

    @Test
    void constructorRehidratacionConservaFechasDadas() {
        LocalDateTime creado = LocalDateTime.of(2026, 10, 1, 9, 0);
        LocalDateTime actualizado = LocalDateTime.of(2026, 10, 2, 14, 15);

        DatosAuditoria auditoria = new DatosAuditoria(creado, actualizado);

        assertEquals(creado, auditoria.getCreadoEn());
        assertEquals(actualizado, auditoria.getActualizadoEn());
    }

    @Test
    void actualizarDevuelveNuevaInstanciaPreservandoCreadoEn() {
        Clock relojInicial = Clock.fixed(Instant.parse("2026-11-18T10:00:00Z"), ZoneOffset.UTC);
        Clock relojPosterior = Clock.fixed(Instant.parse("2026-11-18T12:30:00Z"), ZoneOffset.UTC);

        DatosAuditoria inicial = new DatosAuditoria(relojInicial);
        DatosAuditoria actualizada = inicial.actualizar(relojPosterior);

        assertEquals(inicial.getCreadoEn(), actualizada.getCreadoEn());
        assertEquals(LocalDateTime.of(2026, 11, 18, 12, 30, 0), actualizada.getActualizadoEn());
        assertNotEquals(inicial, actualizada);
    }

    @Test
    void constructorConParametrosNulosLanzaExcepcion() {
        LocalDateTime fecha = LocalDateTime.of(2026, 10, 1, 9, 0);

        assertThrows(NullPointerException.class, () -> new DatosAuditoria((Clock) null));
        assertThrows(NullPointerException.class, () -> new DatosAuditoria(null, fecha));
        assertThrows(NullPointerException.class, () -> new DatosAuditoria(fecha, null));
    }

    @Test
    void equalsYHashCodeComparanPorValor() {
        LocalDateTime creado = LocalDateTime.of(2026, 10, 1, 9, 0);
        LocalDateTime actualizado = LocalDateTime.of(2026, 10, 2, 14, 15);

        DatosAuditoria a = new DatosAuditoria(creado, actualizado);
        DatosAuditoria b = new DatosAuditoria(creado, actualizado);

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }
}
