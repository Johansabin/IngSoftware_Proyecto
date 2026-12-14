package pe.edu.unsa.menteencasa.seguimiento.domain;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import pe.edu.unsa.menteencasa.comun.DatosAuditoria;

/**
 * Aggregate Root de la bitacora emocional de un estudiante: acumula sus
 * registros diarios y calcula resumenes semanales usando variables locales
 * y funciones puras (sin campos temporales mutables).
 */
public class BitacoraEmocional {

    private static final int OFFSET_ULTIMO_DIA_DE_SEMANA = 6;
    private static final String MSG_SEMANA_OBLIGATORIA = "La semana es obligatoria";

    private final UUID id;
    private final UUID estudianteId;
    private final List<Emocion> registros;
    private DatosAuditoria auditoria;
    private final Map<LocalDate, ResumenSemanal> resumenesSemanales;

    public BitacoraEmocional(UUID estudianteId) {
        this.id = UUID.randomUUID();
        this.estudianteId = Objects.requireNonNull(estudianteId, "El id del estudiante es obligatorio");
        this.registros = new ArrayList<>();
        this.auditoria = new DatosAuditoria();
        this.resumenesSemanales = new HashMap<>();
    }

    public UUID getId() {
        return id;
    }

    public UUID getEstudianteId() {
        return estudianteId;
    }

    public List<Emocion> getRegistros() {
        return Collections.unmodifiableList(registros);
    }

    public DatosAuditoria getAuditoria() {
        return auditoria;
    }

    /**
     * Agrega un registro emocional a la bitacora y renueva la auditoria inmutable.
     */
    public void agregarRegistro(Emocion emocion) {
        Objects.requireNonNull(emocion, "La emocion a registrar no puede ser nula");
        registros.add(emocion);
        this.auditoria = this.auditoria.actualizar();
    }

    /**
     * Calcula y guarda el resumen semanal a partir de la semana indicada.
     */
    public void calcularResumenSemanal(LocalDate semana) {
        Objects.requireNonNull(semana, MSG_SEMANA_OBLIGATORIA);
        LocalDate semanaInicio = inicioDeSemana(semana);
        List<Emocion> registrosSemana = obtenerRegistrosDeLaSemana(semanaInicio);
        ResumenSemanal resumen = construirResumenSemanal(registrosSemana, semanaInicio);
        resumenesSemanales.put(semanaInicio, resumen);
    }

    /**
     * Devuelve el resumen semanal previamente calculado para la semana indicada, si existe.
     */
    public ResumenSemanal obtenerResumen(LocalDate semana) {
        Objects.requireNonNull(semana, MSG_SEMANA_OBLIGATORIA);
        return resumenesSemanales.get(inicioDeSemana(semana));
    }

    /**
     * Filtra los registros de esta bitacora correspondientes a la semana que
     * contiene la fecha indicada (lunes a domingo, inclusive).
     */
    public List<Emocion> obtenerRegistrosDeLaSemana(LocalDate semana) {
        Objects.requireNonNull(semana, MSG_SEMANA_OBLIGATORIA);
        LocalDate inicio = inicioDeSemana(semana);
        LocalDate fin = inicio.plusDays(OFFSET_ULTIMO_DIA_DE_SEMANA);
        return registros.stream()
            .filter(emocion -> !emocion.getFecha().isBefore(inicio) && !emocion.getFecha().isAfter(fin))
            .toList();
    }

    /**
     * Fuente unica de verdad para normalizar cualquier fecha al lunes de su semana.
     */
    public static LocalDate inicioDeSemana(LocalDate fecha) {
        Objects.requireNonNull(fecha, "La fecha es obligatoria");
        return fecha.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    /**
     * Funcion pura compartida dentro del dominio para construir un {@link ResumenSemanal}
     * a partir de los registros de una semana.
     */
    static ResumenSemanal construirResumenSemanal(List<Emocion> registrosSemana, LocalDate semanaInicio) {
        double promedio = registrosSemana.stream()
            .mapToInt(Emocion::getValorEscala)
            .average()
            .orElse(0d);
        int diasDePaz = (int) registrosSemana.stream()
            .filter(emocion -> !emocion.indicaEstres())
            .count();
        return new ResumenSemanal(promedio, diasDePaz, semanaInicio);
    }
}
