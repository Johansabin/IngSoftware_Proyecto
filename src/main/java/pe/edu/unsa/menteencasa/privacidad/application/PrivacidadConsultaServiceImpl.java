package pe.edu.unsa.menteencasa.privacidad.application;

import pe.edu.unsa.menteencasa.privacidad.domain.PoliticaPrivacidadRepository;

import java.util.Objects;
import java.util.UUID;

/**
 * Implementación de la consulta pública de consentimiento vigente delegando en {@link PoliticaPrivacidadRepository}.
 */
public class PrivacidadConsultaServiceImpl implements PrivacidadConsultaApi {

    private final PoliticaPrivacidadRepository politicaRepository;

    public PrivacidadConsultaServiceImpl(PoliticaPrivacidadRepository politicaRepository) {
        this.politicaRepository =
                Objects.requireNonNull(politicaRepository, "El repositorio de politicas es obligatorio");
    }

    @Override
    public boolean tieneConsentimientoVigente(UUID estudianteId) {
        if (estudianteId == null) {
            return false;
        }
        return politicaRepository.buscarVigente()
                .map(politica -> politica.estaAceptadaPor(estudianteId))
                .orElse(false);
    }
}
