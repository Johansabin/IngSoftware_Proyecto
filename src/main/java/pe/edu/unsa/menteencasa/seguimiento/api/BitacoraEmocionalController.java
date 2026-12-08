package pe.edu.unsa.menteencasa.seguimiento.api;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.unsa.menteencasa.seguimiento.application.BitacoraEmocionalAppService;
import pe.edu.unsa.menteencasa.seguimiento.application.RegistrarEmocionRequest;
import pe.edu.unsa.menteencasa.seguimiento.domain.Emocion;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * API REST del módulo de Seguimiento Emocional (bitácora, historial, resumen semanal y patrones).
 */
@RestController
@RequestMapping("/api/seguimiento/bitacoras")
public class BitacoraEmocionalController {

    private final BitacoraEmocionalAppService bitacoraAppService;

    public BitacoraEmocionalController(BitacoraEmocionalAppService bitacoraAppService) {
        this.bitacoraAppService = Objects.requireNonNull(
                bitacoraAppService, "El servicio de bitacora emocional es obligatorio");
    }

    @PostMapping("/{estudianteId}/emociones")
    @ResponseStatus(HttpStatus.CREATED)
    public void registrarEmocion(
            @PathVariable UUID estudianteId,
            @RequestBody RegistrarEmocionHttpRequest request) {
        Objects.requireNonNull(request, "El cuerpo de la solicitud es obligatorio");
        bitacoraAppService.registrarEmocion(new RegistrarEmocionRequest(
                estudianteId,
                request.getFecha(),
                request.getTipo(),
                request.getValorEscala(),
                request.getDescripcion()));
    }

    @GetMapping("/{estudianteId}/historial")
    public List<EmocionResponse> obtenerHistorial(
            @PathVariable UUID estudianteId,
            @RequestParam(required = false) LocalDate desde,
            @RequestParam(required = false) LocalDate hasta) {
        if ((desde == null) != (hasta == null)) {
            throw new IllegalArgumentException(
                    "Los parametros 'desde' y 'hasta' deben enviarse juntos para filtrar por rango");
        }
        List<Emocion> registros = (desde != null)
                ? bitacoraAppService.obtenerHistorialPorRango(estudianteId, desde, hasta)
                : bitacoraAppService.obtenerHistorial(estudianteId);
        return registros.stream()
                .map(EmocionResponse::new)
                .toList();
    }

    @GetMapping("/{estudianteId}/resumen-semanal")
    public ResumenSemanalResponse obtenerResumenSemanal(
            @PathVariable UUID estudianteId,
            @RequestParam LocalDate semana) {
        return new ResumenSemanalResponse(bitacoraAppService.obtenerResumenSemanal(estudianteId, semana));
    }

    @GetMapping("/{estudianteId}/patrones-estres")
    public List<String> detectarPatronesDeEstres(@PathVariable UUID estudianteId) {
        return bitacoraAppService.detectarPatronesDeEstres(estudianteId);
    }
}
