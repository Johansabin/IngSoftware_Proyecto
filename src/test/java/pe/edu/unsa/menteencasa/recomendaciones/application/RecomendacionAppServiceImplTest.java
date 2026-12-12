package pe.edu.unsa.menteencasa.recomendaciones.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import pe.edu.unsa.menteencasa.recomendaciones.domain.Recomendacion;
import pe.edu.unsa.menteencasa.recomendaciones.domain.RecomendacionFactory;
import pe.edu.unsa.menteencasa.recomendaciones.domain.RecomendacionInvalidaException;
import pe.edu.unsa.menteencasa.recomendaciones.domain.RecomendacionRepository;
import pe.edu.unsa.menteencasa.recomendaciones.domain.TiposRecomendacion;

@ExtendWith(MockitoExtension.class)
class RecomendacionAppServiceImplTest {

    @Mock
    private RecomendacionRepository repositorioMock;

    private RecomendacionAppServiceImpl servicio;

    @BeforeEach
    void setUp() {
        // Arrange (comun)
        servicio = new RecomendacionAppServiceImpl(repositorioMock);
    }

    @Test
    @DisplayName("constructor: rechaza un repositorio nulo")
    void constructor_repositorioNulo_lanzaExcepcion() {
        assertThrows(NullPointerException.class, () -> new RecomendacionAppServiceImpl(null));
    }

    // ------------------------------------------------------ crearRecomendacion

    @Test
    @DisplayName("crearRecomendacion: guarda la recomendacion y devuelve su id")
    void crearRecomendacion_datosValidos_guardaYDevuelveId() {
        // Arrange
        CrearRecomendacionRequest solicitud = new CrearRecomendacionRequest("Caminata", "15 minutos", "ACTIVIDAD");

        // Act
        UUID id = servicio.crearRecomendacion(solicitud);

        // Assert
        ArgumentCaptor<Recomendacion> captor = ArgumentCaptor.forClass(Recomendacion.class);
        verify(repositorioMock).guardar(captor.capture());
        assertEquals(id, captor.getValue().getId());
        assertEquals("Caminata", captor.getValue().getTitulo());
        assertEquals("ACTIVIDAD", captor.getValue().getTipo());
    }

    @Test
    @DisplayName("crearRecomendacion: rechaza una solicitud nula sin tocar el repositorio")
    void crearRecomendacion_solicitudNula_lanzaExcepcion() {
        assertThrows(NullPointerException.class, () -> servicio.crearRecomendacion(null));
        verifyNoInteractions(repositorioMock);
    }

    @Test
    @DisplayName("crearRecomendacion: un titulo vacio lanza excepcion de dominio y no guarda")
    void crearRecomendacion_tituloVacio_lanzaExcepcionSinGuardar() {
        // Arrange
        CrearRecomendacionRequest invalida = new CrearRecomendacionRequest("  ", "contenido", "CONSEJO");

        // Act & Assert
        assertThrows(RecomendacionInvalidaException.class, () -> servicio.crearRecomendacion(invalida));
        verify(repositorioMock, never()).guardar(any());
    }

    // ---------------------------------------------------- obtenerRecomendacion

    @Test
    @DisplayName("obtenerRecomendacion: devuelve la recomendacion si existe")
    void obtenerRecomendacion_existe_laDevuelve() {
        // Arrange
        Recomendacion recomendacion = RecomendacionFactory.crearConsejo("Diario", "Escribe 10 minutos");
        when(repositorioMock.buscarPorId(recomendacion.getId())).thenReturn(Optional.of(recomendacion));

        // Act & Assert
        assertSame(recomendacion, servicio.obtenerRecomendacion(recomendacion.getId()));
    }

    @Test
    @DisplayName("obtenerRecomendacion: lanza NotFound si no existe")
    void obtenerRecomendacion_noExiste_lanzaNotFound() {
        // Arrange
        UUID id = UUID.randomUUID();
        when(repositorioMock.buscarPorId(id)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RecomendacionNotFoundException.class, () -> servicio.obtenerRecomendacion(id));
    }

    @Test
    @DisplayName("obtenerRecomendacion: rechaza un id nulo sin tocar el repositorio")
    void obtenerRecomendacion_idNulo_lanzaExcepcion() {
        assertThrows(NullPointerException.class, () -> servicio.obtenerRecomendacion(null));
        verifyNoInteractions(repositorioMock);
    }

    // ------------------------------------------------------------ consultas

    @Test
    @DisplayName("listarRecomendaciones: devuelve lo que entrega el repositorio")
    void listarRecomendaciones_devuelveTodas() {
        // Arrange
        List<Recomendacion> todas = List.of(
                RecomendacionFactory.crearConsejo("Diario", "10 minutos"),
                RecomendacionFactory.crearActividad("Caminata", "15 minutos"));
        when(repositorioMock.listarTodas()).thenReturn(todas);

        // Act & Assert
        assertEquals(todas, servicio.listarRecomendaciones());
    }

    @Test
    @DisplayName("buscarPorTipo: delega la busqueda en el repositorio")
    void buscarPorTipo_delegaEnElRepositorio() {
        // Arrange
        List<Recomendacion> consejos = List.of(RecomendacionFactory.crearConsejo("Diario", "10 minutos"));
        when(repositorioMock.buscarPorTipo("CONSEJO")).thenReturn(consejos);

        // Act & Assert
        assertEquals(consejos, servicio.buscarPorTipo("CONSEJO"));
    }

    @Test
    @DisplayName("listarActividadesSugeridas: devuelve las actividades ordenadas por titulo")
    void listarActividadesSugeridas_ordenaPorTitulo() {
        // Arrange
        Recomendacion meditar = RecomendacionFactory.crearActividad("Meditar", "10 minutos");
        Recomendacion caminata = RecomendacionFactory.crearActividad("Caminata", "15 minutos");
        when(repositorioMock.buscarPorTipo(TiposRecomendacion.ACTIVIDAD)).thenReturn(List.of(meditar, caminata));

        // Act
        List<Recomendacion> actividades = servicio.listarActividadesSugeridas();

        // Assert
        assertEquals(List.of(caminata, meditar), actividades);
    }

    @Test
    @DisplayName("listarTitulosPorTipo: titulos en mayusculas y sin duplicados")
    void listarTitulosPorTipo_normalizaYQuitaDuplicados() {
        // Arrange
        when(repositorioMock.buscarPorTipo("CONSEJO")).thenReturn(List.of(
                RecomendacionFactory.crearConsejo("Respiracion", "Tecnica 4-7-8"),
                RecomendacionFactory.crearConsejo("respiracion", "Variante"),
                RecomendacionFactory.crearConsejo("Diario", "10 minutos")));

        // Act & Assert
        assertEquals(List.of("RESPIRACION", "DIARIO"), servicio.listarTitulosPorTipo("CONSEJO"));
    }

    // ------------------------------------------------------ eliminarRecomendacion

    @Test
    @DisplayName("eliminarRecomendacion: delega la eliminacion en el repositorio")
    void eliminarRecomendacion_delegaEnElRepositorio() {
        UUID id = UUID.randomUUID();

        servicio.eliminarRecomendacion(id);

        verify(repositorioMock).eliminar(id);
    }

    @Test
    @DisplayName("eliminarRecomendacion: rechaza un id nulo sin tocar el repositorio")
    void eliminarRecomendacion_idNulo_lanzaExcepcion() {
        assertThrows(NullPointerException.class, () -> servicio.eliminarRecomendacion(null));
        verifyNoInteractions(repositorioMock);
    }
}