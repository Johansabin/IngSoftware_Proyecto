package pe.edu.unsa.menteencasa.seguimiento.domain;

import java.util.Objects;

/**
 * Representa la intensidad de una emocion registrada por un estudiante.
 *
 * <p>Value Object inmutable: la categoria se deriva internamente a partir del
 * valor y se modela mediante el enum tipado {@link CategoriaEmocional}.</p>
 */
public class EscalaEmocional {

    private static final int VALOR_MINIMO = 1;
    private static final int VALOR_MAXIMO = 10;
    private static final int LIMITE_BAJO = 3;
    private static final int LIMITE_MEDIO = 7;

    private final int valor;
    private final CategoriaEmocional categoria;

    /**
     * Crea una escala emocional calculando automaticamente su categoria.
     *
     * @param valor intensidad emocional entre {@value #VALOR_MINIMO} y {@value #VALOR_MAXIMO}
     * @throws IllegalArgumentException si el valor esta fuera de rango
     */
    public EscalaEmocional(int valor) {
        validarRango(valor);
        this.valor = valor;
        this.categoria = categorizar(valor);
    }

    private static void validarRango(int valor) {
        if (valor < VALOR_MINIMO || valor > VALOR_MAXIMO) {
            throw new IllegalArgumentException(
                "El valor de la escala debe estar entre " + VALOR_MINIMO + " y " + VALOR_MAXIMO
                    + ", pero se recibio " + valor);
        }
    }

    private static CategoriaEmocional categorizar(int valor) {
        if (valor <= LIMITE_BAJO) {
            return CategoriaEmocional.BAJO;
        }
        if (valor <= LIMITE_MEDIO) {
            return CategoriaEmocional.MEDIO;
        }
        return CategoriaEmocional.ALTO;
    }

    public int getValor() {
        return valor;
    }

    /**
     * Devuelve la categoria tipada de la escala emocional.
     */
    public CategoriaEmocional getCategoriaEmocional() {
        return categoria;
    }

    /**
     * Devuelve el nombre de la categoria ("BAJO", "MEDIO", "ALTO") por compatibilidad.
     */
    public String getCategoria() {
        return categoria.name();
    }

    /**
     * Indica si esta escala corresponde a un nivel de estres alto.
     */
    public boolean esAlta() {
        return categoria == CategoriaEmocional.ALTO;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof EscalaEmocional that)) {
            return false;
        }
        return valor == that.valor;
    }

    @Override
    public int hashCode() {
        return Objects.hash(valor);
    }

    @Override
    public String toString() {
        return "EscalaEmocional{valor=" + valor + ", categoria=" + categoria + "}";
    }
}
