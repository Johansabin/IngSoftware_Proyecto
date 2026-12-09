package pe.edu.unsa.menteencasa.privacidad.infrastructure;

import pe.edu.unsa.menteencasa.privacidad.domain.PoliticaPrivacidad;
import pe.edu.unsa.menteencasa.privacidad.domain.PoliticaPrivacidadRepository;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class InMemoryPoliticaPrivacidadRepository implements PoliticaPrivacidadRepository {

    // Tabla version -> politica; el orden de insercion define cual es la vigente.
    private final Map<String, PoliticaPrivacidad> tabla = new LinkedHashMap<>();

    @Override
    public synchronized void guardar(PoliticaPrivacidad politica) {
        Objects.requireNonNull(politica, "La politica a guardar es obligatoria");
        tabla.remove(politica.getVersion());          // re-guardar la mueve al final
        tabla.put(politica.getVersion(), politica);
    }

    @Override
    public synchronized Optional<PoliticaPrivacidad> buscarVigente() {
        return tabla.values().stream().reduce((anterior, ultima) -> ultima);
    }

    @Override
    public synchronized Optional<PoliticaPrivacidad> buscarPorVersion(String version) {
        Objects.requireNonNull(version, "La version es obligatoria");
        return Optional.ofNullable(tabla.get(version));
    }
}