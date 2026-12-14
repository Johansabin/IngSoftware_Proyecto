package pe.edu.unsa.menteencasa.privacidad.application;

import java.util.UUID;

/**
 * Contrato público de consulta de consentimientos expuesto por Privacidad hacia otros Bounded Contexts.
 */
public interface PrivacidadConsultaApi {

    boolean tieneConsentimientoVigente(UUID estudianteId);
}
