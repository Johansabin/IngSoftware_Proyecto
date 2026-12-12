package pe.edu.unsa.menteencasa.privacidad.api;

import pe.edu.unsa.menteencasa.privacidad.domain.PoliticaPrivacidad;

import java.util.UUID;

public class PoliticaPrivacidadResponse {

    private final UUID id;
    private final String version;
    private final String contenido;

    public PoliticaPrivacidadResponse(PoliticaPrivacidad politica) {
        this.id = politica.getId();
        this.version = politica.getVersion();
        this.contenido = politica.getContenido();
    }

    public UUID getId() { return id; }
    public String getVersion() { return version; }
    public String getContenido() { return contenido; }
}