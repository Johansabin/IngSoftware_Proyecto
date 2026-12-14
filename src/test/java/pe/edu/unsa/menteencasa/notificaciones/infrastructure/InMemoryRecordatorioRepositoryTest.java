package pe.edu.unsa.menteencasa.notificaciones.infrastructure;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pe.edu.unsa.menteencasa.notificaciones.domain.Recordatorio;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryRecordatorioRepositoryTest {

    private InMemoryRecordatorioRepository repository;
    private UUID estudianteId;
    private Recordatorio recordatorioPrueba;

    @BeforeEach
    void setUp() {
        repository = new InMemoryRecordatorioRepository();
        estudianteId = UUID.randomUUID();
        recordatorioPrueba = new Recordatorio(
                estudianteId,
                "Sesión de tutoría",
                LocalDateTime.now().plusDays(2));
    }

    @AfterEach
    void tearDown() {
        repository.limpiar();
    }

    @Test
    void adicionarYBuscarPersisteCorrectamente() {
        repository.adicionar(recordatorioPrueba);
        Recordatorio encontrado = repository.buscar(recordatorioPrueba.getId());

        assertNotNull(encontrado);
        assertEquals(recordatorioPrueba.getId(), encontrado.getId());
        assertEquals("Sesión de tutoría", encontrado.getMensaje());
    }

    @Test
    void adicionarNuloLanzaExcepcion() {
        assertThrows(NullPointerException.class, () -> repository.adicionar(null));
    }

    @Test
    void eliminarRecordatorioExistenteLoRemueveDeLaPersistencia() {
        repository.adicionar(recordatorioPrueba);
        assertNotNull(repository.buscar(recordatorioPrueba.getId()));

        repository.eliminar(recordatorioPrueba.getId());

        assertNull(repository.buscar(recordatorioPrueba.getId()));
    }

    @Test
    void listarPorEstudianteRetornaSoloLosDelEstudianteSolicitado() {
        UUID otroEstudianteId = UUID.randomUUID();
        Recordatorio r1 = new Recordatorio(estudianteId, "Recordatorio 1", LocalDateTime.now().plusDays(1));
        Recordatorio r2 = new Recordatorio(estudianteId, "Recordatorio 2", LocalDateTime.now().plusDays(3));
        Recordatorio r3 = new Recordatorio(otroEstudianteId, "Otro estudiante", LocalDateTime.now().plusDays(1));

        repository.adicionar(r1);
        repository.adicionar(r2);
        repository.adicionar(r3);

        List<Recordatorio> recordatoriosEstudiante = repository.listarPorEstudiante(estudianteId);

        assertEquals(2, recordatoriosEstudiante.size());
        assertTrue(recordatoriosEstudiante.stream().allMatch(r -> r.getEstudianteId().equals(estudianteId)));
    }

    @Test
    void listarPorEstudianteNuloRetornaListaVacia() {
        assertTrue(repository.listarPorEstudiante(null).isEmpty());
    }
}
