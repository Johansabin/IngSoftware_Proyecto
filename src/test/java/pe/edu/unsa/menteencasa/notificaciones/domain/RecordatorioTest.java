package pe.edu.unsa.menteencasa.notificaciones.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RecordatorioTest {

    @Test
    void constructorConMensajeVacioLanzaExcepcion() {
        UUID estudianteId = UUID.randomUUID();
        LocalDateTime fechaValida = LocalDateTime.now().plusDays(1);

        assertThrows(IllegalArgumentException.class,
                () -> new Recordatorio(estudianteId, "", fechaValida));
        assertThrows(IllegalArgumentException.class,
                () -> new Recordatorio(estudianteId, "   ", fechaValida));
        assertThrows(IllegalArgumentException.class,
                () -> new Recordatorio(estudianteId, null, fechaValida));
    }

    @Test
    void constructorConEstudianteNuloLanzaExcepcion() {
        LocalDateTime fechaValida = LocalDateTime.now().plusDays(1);

        assertThrows(IllegalArgumentException.class,
                () -> new Recordatorio(null, "Cita con el psicólogo", fechaValida));
    }

    @Test
    void constructorConFechaNulaLanzaExcepcion() {
        UUID estudianteId = UUID.randomUUID();

        assertThrows(IllegalArgumentException.class,
                () -> new Recordatorio(estudianteId, "Cita con el psicólogo", null));
    }

    @Test
    void constructorConDatosValidosCreaInstanciaActivaConAuditoria() {
        UUID estudianteId = UUID.randomUUID();
        String mensajeValido = "Cita con el psicólogo";
        LocalDateTime fechaValida = LocalDateTime.now().plusDays(1);

        Recordatorio recordatorio = new Recordatorio(estudianteId, mensajeValido, fechaValida);

        assertNotNull(recordatorio.getId());
        assertEquals(mensajeValido, recordatorio.getMensaje());
        assertEquals(estudianteId, recordatorio.getEstudianteId());
        assertEquals(fechaValida, recordatorio.getFechaProgramada());
        assertTrue(recordatorio.isActivo());
        assertNotNull(recordatorio.getAuditoria());
        assertNotNull(recordatorio.getAuditoria().getCreadoEn());
    }

    @Test
    void desactivarRecordatorioActivoQuedaInactivo() {
        UUID estudianteId = UUID.randomUUID();
        Recordatorio recordatorio = new Recordatorio(
                estudianteId, "Revisar tarea", LocalDateTime.now().plusDays(1));

        recordatorio.desactivar();

        assertFalse(recordatorio.isActivo());
        assertNotNull(recordatorio.getAuditoria().getActualizadoEn());
    }
}
