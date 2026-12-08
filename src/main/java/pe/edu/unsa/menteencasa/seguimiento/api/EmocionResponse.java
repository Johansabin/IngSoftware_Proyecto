package pe.edu.unsa.menteencasa.seguimiento.api;

import pe.edu.unsa.menteencasa.seguimiento.domain.Emocion;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Representación HTTP de un registro {@link Emocion}.
 */
public record EmocionResponse(
        UUID id,
        LocalDate fecha,
        String tipo,
        int valorEscala,
        String categoria,
        String descripcion,
        boolean indicaEstres
) {

    public EmocionResponse(Emocion emocion) {
        this(
                emocion.getId(),
                emocion.getFecha(),
                emocion.getTipo(),
                emocion.getValorEscala(),
                emocion.getEscala().getCategoria(),
                emocion.getDescripcion(),
                emocion.indicaEstres());
    }
}
