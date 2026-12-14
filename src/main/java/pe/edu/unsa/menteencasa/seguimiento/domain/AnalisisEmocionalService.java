package pe.edu.unsa.menteencasa.seguimiento.domain;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Servicio de dominio que orquesta el analisis emocional de una bitacora.
 *
 * <p>Estilo de programacion aplicado: <b>Pipeline</b>. Cada paso del analisis
 * es una funcion pura ({@code Function<Entrada, Salida>}) sin estado compartido;
 * reutiliza la fuente unica de verdad de {@link BitacoraEmocional} para el
 * calculo semanal y registra unicamente mensajes genericos en el log sin volcar
 * datos emocionales del estudiante.</p>
 */
public class AnalisisEmocionalService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AnalisisEmocionalService.class);

    // Umbral de dias con el mismo tipo de emocion de estres para
    // considerar que existe un patron sostenido (no un evento aislado).
    private static final int MINIMO_DIAS_PATRON = 3;

    /**
     * Genera y retorna el resumen semanal de una bitacora mediante una tuberia
     * de funciones puras, registrando un evento generico sin datos sensibles.
     */
    public ResumenSemanal generarResumen(BitacoraEmocional bitacora, LocalDate semana) {
        Objects.requireNonNull(bitacora, "La bitacora es obligatoria");
        Objects.requireNonNull(semana, "La semana es obligatoria");

        LocalDate semanaInicio = BitacoraEmocional.inicioDeSemana(semana);

        Function<BitacoraEmocional, List<Emocion>> obtenerRegistrosDeLaSemana =
            b -> b.obtenerRegistrosDeLaSemana(semanaInicio);

        Function<List<Emocion>, ResumenSemanal> construirResumen =
            registros -> BitacoraEmocional.construirResumenSemanal(registros, semanaInicio);

        ResumenSemanal resumen = obtenerRegistrosDeLaSemana
            .andThen(construirResumen)
            .apply(bitacora);

        registrarResumen();
        return resumen;
    }

    /**
     * Detecta y retorna los tipos de emocion con patrones de estres sostenido
     * (al menos {@value #MINIMO_DIAS_PATRON} registros de estres del mismo tipo).
     */
    public List<String> detectarPatronesDeEstres(BitacoraEmocional bitacora) {
        Objects.requireNonNull(bitacora, "La bitacora es obligatoria");

        Function<BitacoraEmocional, List<Emocion>> obtenerRegistrosDeEstres =
            b -> soloRegistrosDeEstres(b.getRegistros());

        Function<List<Emocion>, Map<String, Long>> agruparPorTipo =
            AnalisisEmocionalService::contarPorTipo;

        Function<Map<String, Long>, List<String>> detectarTiposConPatron =
            conteos -> conteos.entrySet().stream()
                .filter(entrada -> entrada.getValue() >= MINIMO_DIAS_PATRON)
                .map(Map.Entry::getKey)
                .sorted()
                .toList();

        List<String> patrones = obtenerRegistrosDeEstres
            .andThen(agruparPorTipo)
            .andThen(detectarTiposConPatron)
            .apply(bitacora);

        registrarPatrones(patrones);
        return patrones;
    }

    private static List<Emocion> soloRegistrosDeEstres(List<Emocion> registros) {
        return registros.stream()
            .filter(Emocion::indicaEstres)
            .toList();
    }

    private static Map<String, Long> contarPorTipo(List<Emocion> registros) {
        Map<String, Long> conteos = new HashMap<>();
        for (Emocion emocion : registros) {
            conteos.merge(emocion.getTipo(), 1L, Long::sum);
        }
        return conteos;
    }

    // Privacidad: el log nunca incluye el ResumenSemanal ni los tipos de emocion
    // del estudiante; solo mensajes genericos y conteos agregados.
    private static void registrarResumen() {
        LOGGER.info("Resumen semanal generado");
    }

    private static void registrarPatrones(List<String> patrones) {
        if (patrones.isEmpty()) {
            LOGGER.info("No se detectaron patrones de estres sostenido");
            return;
        }
        LOGGER.info("Se detectaron {} patron(es) de estres sostenido", patrones.size());
    }
}
