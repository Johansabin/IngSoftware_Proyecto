package pe.edu.unsa.menteencasa.privacidad.domain;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pe.edu.unsa.menteencasa.privacidad.infrastructure.InMemoryPoliticaPrivacidadRepository;

class InMemoryPoliticaPrivacidadRepositoryConcurrenciaTest {

    private static final int HILOS = 8;
    private static final int GUARDADOS_POR_HILO = 500;

    @Test
    @DisplayName("guardar y consultar vigente en paralelo no pierde politicas ni lanza excepciones")
    void guardarYConsultarEnParalelo() throws Exception {
        // Arrange
        PoliticaPrivacidadRepository repositorio = new InMemoryPoliticaPrivacidadRepository();
        ExecutorService pool = Executors.newFixedThreadPool(HILOS);
        CountDownLatch salida = new CountDownLatch(1);
        List<Future<?>> tareas = new ArrayList<>();

        try {
            // Act
            for (int h = 0; h < HILOS; h++) {
                final int hilo = h;
                tareas.add(pool.submit(() -> {
                    salida.await();
                    for (int i = 0; i < GUARDADOS_POR_HILO; i++) {
                        repositorio.guardar(new PoliticaPrivacidad("v" + hilo + "." + i, "texto"));
                        repositorio.buscarVigente();
                    }
                    return null;
                }));
            }
            salida.countDown();
            for (Future<?> tarea : tareas) {
                tarea.get(10, TimeUnit.SECONDS);
            }
        } finally {
            pool.shutdownNow();
        }

        // Assert: ninguna version se perdio
        for (int h = 0; h < HILOS; h++) {
            for (int i = 0; i < GUARDADOS_POR_HILO; i++) {
                assertTrue(repositorio.buscarPorVersion("v" + h + "." + i).isPresent());
            }
        }
        assertTrue(repositorio.buscarVigente().isPresent());
    }
}