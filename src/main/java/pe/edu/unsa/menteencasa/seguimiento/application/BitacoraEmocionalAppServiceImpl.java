package pe.edu.unsa.menteencasa.seguimiento.application;

import pe.edu.unsa.menteencasa.seguimiento.domain.AnalisisEmocionalService;
import pe.edu.unsa.menteencasa.seguimiento.domain.BitacoraEmocional;
import pe.edu.unsa.menteencasa.seguimiento.domain.BitacoraEmocionalFactory;
import pe.edu.unsa.menteencasa.seguimiento.domain.BitacoraEmocionalRepository;
import pe.edu.unsa.menteencasa.seguimiento.domain.Emocion;
import pe.edu.unsa.menteencasa.seguimiento.domain.EscalaEmocional;
import pe.edu.unsa.menteencasa.seguimiento.domain.ResumenSemanal;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Implementacion de los casos de uso de la bitacora emocional.
 *
 * <p>Delega las reglas al dominio ({@link BitacoraEmocional} y
 * {@link AnalisisEmocionalService}) y la persistencia al repositorio,
 * que se recibe por su interfaz (inversion de dependencias).</p>
 */
public class BitacoraEmocionalAppServiceImpl implements BitacoraEmocionalAppService {

    private static final String MSG_ESTUDIANTE_OBLIGATORIO = "El id del estudiante es obligatorio";

    private final BitacoraEmocionalRepository bitacoraRepository;
    private final AnalisisEmocionalService analisisEmocionalService;

    public BitacoraEmocionalAppServiceImpl(BitacoraEmocionalRepository bitacoraRepository) {
        this(bitacoraRepository, new AnalisisEmocionalService());
    }

    public BitacoraEmocionalAppServiceImpl(
            BitacoraEmocionalRepository bitacoraRepository,
            AnalisisEmocionalService analisisEmocionalService) {
        this.bitacoraRepository =
                Objects.requireNonNull(bitacoraRepository, "El repositorio de bitacoras es obligatorio");
        this.analisisEmocionalService =
                Objects.requireNonNull(analisisEmocionalService, "El servicio de analisis emocional es obligatorio");
    }

    @Override
    public void registrarEmocion(UUID estudianteId, Emocion emocion) {
        Objects.requireNonNull(estudianteId, MSG_ESTUDIANTE_OBLIGATORIO);
        Objects.requireNonNull(emocion, "La emocion a registrar es obligatoria");

        BitacoraEmocional bitacora = bitacoraRepository.buscarPorEstudiante(estudianteId)
                .orElseGet(() -> BitacoraEmocionalFactory.crearParaEstudiante(estudianteId));
        bitacora.agregarRegistro(emocion);
        bitacoraRepository.guardar(bitacora);
    }

    @Override
    public Emocion registrarEmocion(RegistrarEmocionRequest request) {
        Objects.requireNonNull(request, "La solicitud de registro es obligatoria");
        Emocion emocion = new Emocion(
                request.getFecha(),
                request.getTipo(),
                new EscalaEmocional(request.getValorEscala()),
                request.getDescripcion());
        registrarEmocion(request.getEstudianteId(), emocion);
        return emocion;
    }

    @Override
    public ResumenSemanal obtenerResumenSemanal(UUID estudianteId, LocalDate semana) {
        Objects.requireNonNull(estudianteId, MSG_ESTUDIANTE_OBLIGATORIO);
        Objects.requireNonNull(semana, "La semana es obligatoria");

        BitacoraEmocional bitacora = bitacoraRepository.buscarPorEstudiante(estudianteId)
                .orElseThrow(() -> new BitacoraNotFoundException(estudianteId));
        bitacora.calcularResumenSemanal(semana);
        bitacoraRepository.guardar(bitacora);
        return bitacora.obtenerResumen(semana);
    }

    @Override
    public List<Emocion> obtenerHistorial(UUID estudianteId) {
        Objects.requireNonNull(estudianteId, MSG_ESTUDIANTE_OBLIGATORIO);

        return bitacoraRepository.buscarPorEstudiante(estudianteId)
                .map(BitacoraEmocional::getRegistros)
                .orElseGet(List::of);
    }

    @Override
    public List<Emocion> obtenerHistorialPorRango(UUID estudianteId, LocalDate desde, LocalDate hasta) {
        Objects.requireNonNull(estudianteId, MSG_ESTUDIANTE_OBLIGATORIO);
        Objects.requireNonNull(desde, "La fecha 'desde' es obligatoria");
        Objects.requireNonNull(hasta, "La fecha 'hasta' es obligatoria");
        if (desde.isAfter(hasta)) {
            throw new IllegalArgumentException(
                "La fecha 'desde' (" + desde + ") no puede ser posterior a 'hasta' (" + hasta + ")");
        }

        return bitacoraRepository.buscarPorRangoFecha(estudianteId, desde, hasta);
    }

    @Override
    public List<String> detectarPatronesDeEstres(UUID estudianteId) {
        Objects.requireNonNull(estudianteId, MSG_ESTUDIANTE_OBLIGATORIO);

        BitacoraEmocional bitacora = bitacoraRepository.buscarPorEstudiante(estudianteId)
                .orElseThrow(() -> new BitacoraNotFoundException(estudianteId));
        return analisisEmocionalService.detectarPatronesDeEstres(bitacora);
    }
}
