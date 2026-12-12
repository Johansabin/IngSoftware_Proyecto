package pe.edu.unsa.menteencasa.seguimiento.api;

import pe.edu.unsa.menteencasa.seguimiento.domain.ResumenSemanal;

import java.time.LocalDate;

/**
 * Representación HTTP de un {@link ResumenSemanal}.
 */
public record ResumenSemanalResponse(
        LocalDate semanaInicio,
        double promedioEstres,
        int diasDePaz
) {

    public ResumenSemanalResponse(ResumenSemanal resumen) {
        this(
                resumen.getSemanaInicio(),
                resumen.getPromedioEstres(),
                resumen.getDiasDePaz());
    }
}
