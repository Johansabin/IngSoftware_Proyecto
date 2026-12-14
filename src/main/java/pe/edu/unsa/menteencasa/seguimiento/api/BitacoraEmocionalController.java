package pe.edu.unsa.menteencasa.seguimiento.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.unsa.menteencasa.comun.AccesoDenegadoException;
import pe.edu.unsa.menteencasa.comun.AutorizacionRequestHelper;
import pe.edu.unsa.menteencasa.seguimiento.application.BitacoraEmocionalAppService;
import pe.edu.unsa.menteencasa.seguimiento.application.BitacoraNotFoundException;
import pe.edu.unsa.menteencasa.seguimiento.application.RegistrarEmocionRequest;
import pe.edu.unsa.menteencasa.seguimiento.domain.Emocion;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * API REST v1 del módulo de Seguimiento Emocional (BC2).
 * Expone endpoints JSON bajo {@code /api/v1/seguimiento} comunicándose
 * con otros contextos exclusivamente por {@link UUID}.
 */
@RestController
@RequestMapping(value = "/api/v1/seguimiento", produces = MediaType.APPLICATION_JSON_VALUE)
public class BitacoraEmocionalController {

    private final BitacoraEmocionalAppService bitacoraAppService;

    public BitacoraEmocionalController(BitacoraEmocionalAppService bitacoraAppService) {
        this.bitacoraAppService = Objects.requireNonNull(
                bitacoraAppService, "El servicio de bitacora emocional es obligatorio");
    }

    @PostMapping(value = "/{estudianteId}/emociones", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public EmocionResponse registrarEmocion(
            @PathVariable UUID estudianteId,
            @RequestBody RegistrarEmocionHttpRequest request) {
        AutorizacionRequestHelper.verificarPropietario(estudianteId);
        Objects.requireNonNull(request, "El cuerpo de la solicitud es obligatorio");
        Emocion registrada = bitacoraAppService.registrarEmocion(new RegistrarEmocionRequest(
                estudianteId,
                request.getFecha(),
                request.getTipo(),
                request.getValorEscala(),
                request.getDescripcion()));
        return new EmocionResponse(registrada);
    }

    @GetMapping("/{estudianteId}/historial")
    public List<EmocionResponse> obtenerHistorial(
            @PathVariable UUID estudianteId,
            @RequestParam(required = false) LocalDate desde,
            @RequestParam(required = false) LocalDate hasta) {
        AutorizacionRequestHelper.verificarPropietario(estudianteId);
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
        AutorizacionRequestHelper.verificarPropietario(estudianteId);
        return new ResumenSemanalResponse(bitacoraAppService.obtenerResumenSemanal(estudianteId, semana));
    }

    @GetMapping("/{estudianteId}/patrones-estres")
    public List<String> detectarPatronesDeEstres(@PathVariable UUID estudianteId) {
        AutorizacionRequestHelper.verificarPropietario(estudianteId);
        return bitacoraAppService.detectarPatronesDeEstres(estudianteId);
    }

    @ExceptionHandler(AccesoDenegadoException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ErrorResponse manejarAccesoDenegado(AccesoDenegadoException ex) {
        String mensaje = ex.getMessage() != null ? ex.getMessage() : "Acceso denegado.";
        return new ErrorResponse("ACCESO_DENEGADO", mensaje);
    }

    @ExceptionHandler(BitacoraNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse manejarBitacoraNoEncontrada(BitacoraNotFoundException ex) {
        return new ErrorResponse("BITACORA_NO_ENCONTRADA", ex.getMessage());
    }

    @ExceptionHandler({IllegalArgumentException.class, NullPointerException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse manejarSolicitudInvalida(RuntimeException ex) {
        return new ErrorResponse("SOLICITUD_INVALIDA", ex.getMessage());
    }
}
