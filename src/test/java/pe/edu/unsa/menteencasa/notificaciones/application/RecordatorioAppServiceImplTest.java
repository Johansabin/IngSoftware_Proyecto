package pe.edu.unsa.menteencasa.notificaciones.application;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.edu.unsa.menteencasa.notificaciones.domain.Recordatorio;
import pe.edu.unsa.menteencasa.notificaciones.domain.RecordatorioRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RecordatorioAppServiceImplTest {

    @Mock
    private RecordatorioRepository recordatorioRepository;

    private RecordatorioAppServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new RecordatorioAppServiceImpl(recordatorioRepository);
    }

    @Test
    void crearRecordatorioGuardaYRetornaId() {
        UUID estudianteId = UUID.randomUUID();
        LocalDateTime fecha = LocalDateTime.now().plusHours(4);
        CrearRecordatorioRequest request = new CrearRecordatorioRequest(
                estudianteId, "Pausa de respiración", fecha);

        UUID id = service.crearRecordatorio(request);

        ArgumentCaptor<Recordatorio> captor = ArgumentCaptor.forClass(Recordatorio.class);
        verify(recordatorioRepository).adicionar(captor.capture());
        Recordatorio guardado = captor.getValue();
        assertNotNull(id);
        assertEquals(id, guardado.getId());
        assertEquals(estudianteId, guardado.getEstudianteId());
        assertEquals("Pausa de respiración", guardado.getMensaje());
    }

    @Test
    void obtenerRecordatorioInexistenteLanzaNotFound() {
        UUID id = UUID.randomUUID();
        when(recordatorioRepository.buscar(id)).thenReturn(null);

        assertThrows(RecordatorioNotFoundException.class, () -> service.obtenerRecordatorio(id));
    }

    @Test
    void listarPorEstudianteDelegaEnRepositorio() {
        UUID estudianteId = UUID.randomUUID();
        Recordatorio recordatorio = new Recordatorio(
                estudianteId, "Registrar bitácora", LocalDateTime.now().plusDays(1));
        when(recordatorioRepository.listarPorEstudiante(estudianteId)).thenReturn(List.of(recordatorio));

        List<Recordatorio> resultado = service.listarPorEstudiante(estudianteId);

        assertEquals(1, resultado.size());
        assertEquals(recordatorio.getId(), resultado.get(0).getId());
    }

    @Test
    void desactivarRecordatorioActualizaEstadoYPersiste() {
        UUID estudianteId = UUID.randomUUID();
        Recordatorio recordatorio = new Recordatorio(
                estudianteId, "Dormir temprano", LocalDateTime.now().plusHours(6));
        when(recordatorioRepository.buscar(recordatorio.getId())).thenReturn(recordatorio);

        Recordatorio actualizado = service.desactivarRecordatorio(recordatorio.getId());

        assertFalse(actualizado.isActivo());
        verify(recordatorioRepository).adicionar(recordatorio);
    }

    @Test
    void eliminarRecordatorioExistenteEliminaDelRepositorio() {
        UUID estudianteId = UUID.randomUUID();
        Recordatorio recordatorio = new Recordatorio(
                estudianteId, "Beber agua", LocalDateTime.now().plusHours(1));
        when(recordatorioRepository.buscar(recordatorio.getId())).thenReturn(recordatorio);

        service.eliminarRecordatorio(recordatorio.getId());

        verify(recordatorioRepository).eliminar(recordatorio.getId());
    }
}
