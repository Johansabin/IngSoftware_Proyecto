package pe.edu.unsa.menteencasa.recomendaciones.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pe.edu.unsa.menteencasa.recomendaciones.infrastructure.InMemoryRecomendacionRepository;

class InMemoryRecomendacionRepositoryConcurrenciaTest {

    private static final int HILOS = 8;
    private static final int GUARDADOS_POR_HILO = 500;

    @Test
    @DisplayName("guardar y listar en paralelo no pierde datos ni lanza excepciones")
    void guardarYListarEnParalelo() throws Exception {
        // Arrange
        RecomendacionRepository repositorio = new InMemoryRecomendacionRepository();
        ExecutorService pool = Executors.newFixedThreadPool(HILOS);
        CountDownLatch salida = new CountDownLatch(1);
        List<Future<?>> tareas = new ArrayList<>();

        try {
            // Act: todos los hilos esperan la señal y arrancan a la vez
            for (int h = 0; h < HILOS; h++) {
                tareas.add(pool.submit(() -> {
                    salida.await();
                    for (int i = 0; i < GUARDADOS_POR_HILO; i++) {
                        repositorio.guardar(RecomendacionFactory.crearConsejo("Titulo", "Contenido"));
                        repositorio.listarTodas();
                    }
                    return null;
                }));
            }
            salida.countDown();
            for (Future<?> tarea : tareas) {
                tarea.get(10, TimeUnit.SECONDS); // relanza cualquier excepcion ocurrida en un hilo
            }
        } finally {
            pool.shutdownNow();
        }

        // Assert
        assertEquals(HILOS * GUARDADOS_POR_HILO, repositorio.listarTodas().size());
    }
}