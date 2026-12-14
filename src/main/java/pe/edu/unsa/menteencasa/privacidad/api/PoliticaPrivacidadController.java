package pe.edu.unsa.menteencasa.privacidad.api;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.unsa.menteencasa.comun.AutorizacionRequestHelper;
import pe.edu.unsa.menteencasa.privacidad.application.PoliticaPrivacidadAppService;
import pe.edu.unsa.menteencasa.privacidad.domain.Consentimiento;

@RestController
@RequestMapping("/api/v1/privacidad")
public class PoliticaPrivacidadController {

    private final PoliticaPrivacidadAppService appService;

    public PoliticaPrivacidadController(PoliticaPrivacidadAppService appService) {
        this.appService = appService;
    }

    @GetMapping("/politica-vigente")
    public PoliticaPrivacidadResponse obtenerPoliticaVigente() {
        return new PoliticaPrivacidadResponse(appService.obtenerPoliticaVigente());
    }

    @PostMapping("/consentimientos")
    @ResponseStatus(HttpStatus.CREATED)
    public void registrarConsentimiento(@RequestBody ConsentimientoHttpRequest request) {
        if (request.getEstudianteId() == null) {
            throw new IllegalArgumentException("El id del estudiante es obligatorio");
        }
        AutorizacionRequestHelper.verificarPropietario(request.getEstudianteId());
        if (request.getAceptado() == null) {
            throw new IllegalArgumentException("El campo aceptado es obligatorio");
        }
        appService.registrarConsentimiento(
                request.getEstudianteId(),
                new Consentimiento(request.getEstudianteId(), request.getAceptado()));
    }
}