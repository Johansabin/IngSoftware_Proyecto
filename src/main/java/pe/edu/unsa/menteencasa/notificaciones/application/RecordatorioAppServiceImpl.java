package pe.edu.unsa.menteencasa.notificaciones.application;

import pe.edu.unsa.menteencasa.autenticacion.application.UsuarioConsultaApi;
import pe.edu.unsa.menteencasa.notificaciones.domain.Recordatorio;
import pe.edu.unsa.menteencasa.notificaciones.domain.RecordatorioRepository;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Implementación de los casos de uso del módulo de Notificaciones.
 * Orquesta el dominio sin contener lógica de infraestructura ni dependencias internas de otros módulos.
 */
public class RecordatorioAppServiceImpl implements RecordatorioAppService {

    private final RecordatorioRepository recordatorioRepository;
    private final UsuarioConsultaApi usuarioConsultaApi;

    public RecordatorioAppServiceImpl(
            RecordatorioRepository recordatorioRepository,
            UsuarioConsultaApi usuarioConsultaApi) {
        this.recordatorioRepository = Objects.requireNonNull(
                recordatorioRepository, "El repositorio de recordatorios no puede ser nulo");
        this.usuarioConsultaApi = Objects.requireNonNull(
                usuarioConsultaApi, "La consulta pública de usuarios no puede ser nula");
    }

    @Override
    public UUID crearRecordatorio(CrearRecordatorioRequest request) {
        Objects.requireNonNull(request, "La solicitud de creación no puede ser nula");
        if (request.estudianteId() == null) {
            throw new IllegalArgumentException("El estudianteId no puede ser nulo");
        }
        if (usuarioConsultaApi.buscarResumenPorId(request.estudianteId()).isEmpty()) {
            throw new EstudianteNoEncontradoException(request.estudianteId());
        }
        Recordatorio recordatorio = new Recordatorio(
                request.estudianteId(),
                request.mensaje(),
                request.fechaProgramada());
        recordatorioRepository.adicionar(recordatorio);
        return recordatorio.getId();
    }

    @Override
    public Recordatorio obtenerRecordatorio(UUID id) {
        Recordatorio recordatorio = recordatorioRepository.buscar(id);
        if (recordatorio == null) {
            throw new RecordatorioNotFoundException(id);
        }
        return recordatorio;
    }

    @Override
    public List<Recordatorio> listarPorEstudiante(UUID estudianteId) {
        Objects.requireNonNull(estudianteId, "El estudianteId no puede ser nulo");
        return recordatorioRepository.listarPorEstudiante(estudianteId);
    }

    @Override
    public Recordatorio desactivarRecordatorio(UUID id) {
        Recordatorio recordatorio = obtenerRecordatorio(id);
        recordatorio.desactivar();
        recordatorioRepository.adicionar(recordatorio);
        return recordatorio;
    }

    @Override
    public void eliminarRecordatorio(UUID id) {
        obtenerRecordatorio(id);
        recordatorioRepository.eliminar(id);
    }
}
