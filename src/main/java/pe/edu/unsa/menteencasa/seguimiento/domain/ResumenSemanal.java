package pe.edu.unsa.menteencasa.seguimiento.domain;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Resultado agregado del analisis emocional de una semana especifica.
 *
 * <p>Value Object inmutable: su igualdad se define por el conjunto completo
 * de sus atributos ({@code promedioEstres}, {@code diasDePaz}, {@code semanaInicio}).</p>
 */
public class ResumenSemanal {

    private final double promedioEstres;
    private final int diasDePaz;
    private final LocalDate semanaInicio;

    public ResumenSemanal(double promedioEstres, int diasDePaz, LocalDate semanaInicio) {
        if (promedioEstres < 0) {
            throw new IllegalArgumentException(
                "El promedio de estres no puede ser negativo, se recibio " + promedioEstres);
        }
        if (diasDePaz < 0) {
            throw new IllegalArgumentException(
                "Los dias de paz no pueden ser negativos, se recibio " + diasDePaz);
        }
        this.promedioEstres = promedioEstres;
        this.diasDePaz = diasDePaz;
        this.semanaInicio = Objects.requireNonNull(semanaInicio, "La semana de inicio es obligatoria");
    }

    public double getPromedioEstres() {
        return promedioEstres;
    }

    public int getDiasDePaz() {
        return diasDePaz;
    }

    public LocalDate getSemanaInicio() {
        return semanaInicio;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof ResumenSemanal that)) {
            return false;
        }
        return Double.compare(that.promedioEstres, promedioEstres) == 0
            && diasDePaz == that.diasDePaz
            && semanaInicio.equals(that.semanaInicio);
    }

    @Override
    public int hashCode() {
        return Objects.hash(promedioEstres, diasDePaz, semanaInicio);
    }

    @Override
    public String toString() {
        return "ResumenSemanal{semanaInicio=" + semanaInicio
            + ", promedioEstres=" + promedioEstres
            + ", diasDePaz=" + diasDePaz + "}";
    }
}
