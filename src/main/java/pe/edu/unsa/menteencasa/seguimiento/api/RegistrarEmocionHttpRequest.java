package pe.edu.unsa.menteencasa.seguimiento.api;

import java.time.LocalDate;

/**
 * Payload HTTP para registrar una emoción en la bitácora de un estudiante.
 */
public class RegistrarEmocionHttpRequest {

    private LocalDate fecha;
    private String tipo;
    private int valorEscala;
    private String descripcion;

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public int getValorEscala() {
        return valorEscala;
    }

    public void setValorEscala(int valorEscala) {
        this.valorEscala = valorEscala;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
}
