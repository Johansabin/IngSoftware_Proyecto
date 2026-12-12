package pe.edu.unsa.menteencasa.seguimiento.application;

import pe.edu.unsa.menteencasa.seguimiento.domain.Emocion;
import pe.edu.unsa.menteencasa.seguimiento.domain.ResumenSemanal;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Casos de uso del bounded context de Seguimiento Emocional.
 * Orquesta el dominio sin contener reglas de negocio.
 */
public interface BitacoraEmocionalAppService {

    /**
     * Registra una emocion en la bitacora del estudiante; la crea si aun no existe.
     */
    void registrarEmocion(UUID estudianteId, Emocion emocion);

    /**
     * Registra una emocion a partir de un DTO de comando de aplicacion y devuelve la emocion creada.
     */
    Emocion registrarEmocion(RegistrarEmocionRequest request);

    /**
     * Calcula y devuelve el resumen de la semana que contiene la fecha indicada.
     *
     * @throws BitacoraNotFoundException si el estudiante no tiene bitacora
     */
    ResumenSemanal obtenerResumenSemanal(UUID estudianteId, LocalDate semana);

    /**
     * Devuelve todos los registros emocionales del estudiante (vacio si no tiene bitacora).
     */
    List<Emocion> obtenerHistorial(UUID estudianteId);

    /**
     * Devuelve los registros emocionales del estudiante dentro del rango de fechas (inclusive).
     */
    List<Emocion> obtenerHistorialPorRango(UUID estudianteId, LocalDate desde, LocalDate hasta);

    /**
     * Detecta y devuelve los tipos de emocion con patrones de estres sostenido.
     *
     * @throws BitacoraNotFoundException si el estudiante no tiene bitacora
     */
    List<String> detectarPatronesDeEstres(UUID estudianteId);
}
