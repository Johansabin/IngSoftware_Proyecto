package pe.edu.unsa.menteencasa.notificaciones.api;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.unsa.menteencasa.comun.AutorizacionRequestHelper;
import pe.edu.unsa.menteencasa.notificaciones.application.CrearRecordatorioRequest;
import pe.edu.unsa.menteencasa.notificaciones.application.RecordatorioAppService;
import pe.edu.unsa.menteencasa.notificaciones.domain.Recordatorio;

import java.util.List;
import java.util.UUID;

/**
 * API REST del módulo de Notificaciones (recordatorios programados).
 */
@RestController
@RequestMapping("/api/v1/notificaciones")
public class RecordatorioController {

    private final RecordatorioAppService recordatorioAppService;

    public RecordatorioController(RecordatorioAppService recordatorioAppService) {
        this.recordatorioAppService = recordatorioAppService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RecordatorioResponse crear(@RequestBody CrearRecordatorioHttpRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("La solicitud de creación no puede ser nula");
        }
        if (request.getEstudianteId() == null) {
            throw new IllegalArgumentException("El estudianteId no puede ser nulo");
        }
        AutorizacionRequestHelper.verificarPropietario(request.getEstudianteId());
        UUID id = recordatorioAppService.crearRecordatorio(new CrearRecordatorioRequest(
                request.getEstudianteId(),
                request.getMensaje(),
                request.getFechaProgramada()));
        return new RecordatorioResponse(recordatorioAppService.obtenerRecordatorio(id));
    }

    @GetMapping("/{id}")
    public RecordatorioResponse obtener(@PathVariable UUID id) {
        Recordatorio recordatorio = recordatorioAppService.obtenerRecordatorio(id);
        AutorizacionRequestHelper.verificarPropietario(recordatorio.getEstudianteId());
        return new RecordatorioResponse(recordatorio);
    }

    @GetMapping
    public List<RecordatorioResponse> listarPorEstudiante(@RequestParam UUID estudianteId) {
        AutorizacionRequestHelper.verificarPropietario(estudianteId);
        return recordatorioAppService.listarPorEstudiante(estudianteId).stream()
                .map(RecordatorioResponse::new)
                .toList();
    }

    @PatchMapping("/{id}/desactivar")
    public RecordatorioResponse desactivar(@PathVariable UUID id) {
        Recordatorio recordatorio = recordatorioAppService.obtenerRecordatorio(id);
        AutorizacionRequestHelper.verificarPropietario(recordatorio.getEstudianteId());
        return new RecordatorioResponse(recordatorioAppService.desactivarRecordatorio(id));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable UUID id) {
        Recordatorio recordatorio = recordatorioAppService.obtenerRecordatorio(id);
        AutorizacionRequestHelper.verificarPropietario(recordatorio.getEstudianteId());
        recordatorioAppService.eliminarRecordatorio(id);
    }
}
