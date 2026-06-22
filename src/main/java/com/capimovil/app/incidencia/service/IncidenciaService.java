package com.capimovil.app.incidencia.service;

import com.capimovil.app.auth.security.SeguimientoJwtPrincipal;
import com.capimovil.app.incidencia.domain.Incidencia;
import com.capimovil.app.incidencia.dto.AtenderIncidenciaRequest;
import com.capimovil.app.incidencia.dto.IncidenciaRequest;
import com.capimovil.app.incidencia.dto.IncidenciaResponse;
import com.capimovil.app.incidencia.repository.IncidenciaRepository;
import com.capimovil.app.integration.notificaciones.SeguimientoNotificacionEvent;
import com.capimovil.app.recorrido.domain.Recorrido;
import com.capimovil.app.recorrido.repository.RecorridoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class IncidenciaService {

    private static final Set<String> TIPOS_VALIDOS = Set.of("RETRASO", "MECANICO", "TRAFICO", "SEGURIDAD", "SALUD", "OTRO");
    private static final Set<String> PRIORIDADES_VALIDAS = Set.of("BAJA", "MEDIA", "ALTA", "CRITICA");

    private final IncidenciaRepository incidenciaRepository;
    private final RecorridoRepository recorridoRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional(readOnly = true)
    public List<IncidenciaResponse> listar() {
        return incidenciaRepository.findByEstadoTrueOrderByFechaHoraDesc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public IncidenciaResponse buscarPorId(UUID idIncidencia) {
        return toResponse(obtenerIncidenciaActiva(idIncidencia));
    }

    @Transactional(readOnly = true)
    public List<IncidenciaResponse> listarPorRecorrido(UUID idRecorrido) {
        return incidenciaRepository.findByIdRecorridoAndEstadoTrueOrderByFechaHoraDesc(idRecorrido)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<IncidenciaResponse> listarPendientes() {
        return incidenciaRepository.findByEstadoIncidenciaAndEstadoTrueOrderByFechaHoraDesc("PENDIENTE")
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public IncidenciaResponse registrar(IncidenciaRequest request, SeguimientoJwtPrincipal principal) {
        String tipo = normalizarTipo(request.tipoIncidencia());
        String prioridad = normalizarPrioridad(request.prioridad());

        Recorrido recorrido = recorridoRepository.findByIdRecorridoAndFechaEliminacionIsNull(request.idRecorrido())
                .orElseThrow(() -> new IllegalArgumentException("Recorrido no encontrado"));

        Incidencia incidencia = Incidencia.builder()
                .idRecorrido(recorrido.getIdRecorrido())
                .codigoRecorrido(recorrido.getCodigoRecorrido())
                .idConductor(recorrido.getIdConductor())
                .idUsuarioConductor(recorrido.getIdUsuarioConductor())
                .nombreConductor(recorrido.getNombreConductor())
                .reportadoPor(principal != null ? principal.usuarioId() : null)
                .usernameReportador(principal != null ? principal.username() : null)
                .codigoIncidencia(generarCodigoIncidencia())
                .tipoIncidencia(tipo)
                .descripcion(request.descripcion().trim())
                .prioridad(prioridad)
                .estadoIncidencia("PENDIENTE")
                .estado(true)
                .build();

        Incidencia guardada = incidenciaRepository.save(incidencia);
        publicarNotificacionIncidencia(guardada);
        return toResponse(guardada);
    }

    @Transactional
    public IncidenciaResponse atender(UUID idIncidencia, AtenderIncidenciaRequest request) {
        Incidencia incidencia = obtenerIncidenciaActiva(idIncidencia);

        if (!"PENDIENTE".equalsIgnoreCase(incidencia.getEstadoIncidencia())) {
            throw new IllegalArgumentException("Solo se pueden atender incidencias PENDIENTES");
        }

        incidencia.setEstadoIncidencia("ATENDIDA");
        incidencia.setSolucion(request.solucion().trim());
        return toResponse(incidenciaRepository.save(incidencia));
    }

    @Transactional
    public IncidenciaResponse cerrar(UUID idIncidencia) {
        Incidencia incidencia = obtenerIncidenciaActiva(idIncidencia);

        if (!"ATENDIDA".equalsIgnoreCase(incidencia.getEstadoIncidencia())) {
            throw new IllegalArgumentException("Solo se pueden cerrar incidencias ATENDIDAS");
        }

        incidencia.setEstadoIncidencia("CERRADA");
        incidencia.setFechaCierre(OffsetDateTime.now());
        return toResponse(incidenciaRepository.save(incidencia));
    }

    @Transactional
    public void eliminar(UUID idIncidencia) {
        Incidencia incidencia = obtenerIncidenciaActiva(idIncidencia);
        incidencia.setEstado(false);
        incidenciaRepository.save(incidencia);
    }

    private Incidencia obtenerIncidenciaActiva(UUID idIncidencia) {
        return incidenciaRepository.findByIdIncidenciaAndEstadoTrue(idIncidencia)
                .orElseThrow(() -> new IllegalArgumentException("Incidencia no encontrada"));
    }

    private String normalizarTipo(String tipoIncidencia) {
        if (tipoIncidencia == null || tipoIncidencia.isBlank()) {
            throw new IllegalArgumentException("El tipo de incidencia es obligatorio");
        }

        String tipo = tipoIncidencia.trim().toUpperCase();
        if (!TIPOS_VALIDOS.contains(tipo)) {
            throw new IllegalArgumentException("Tipo de incidencia no valido");
        }

        return tipo;
    }

    private String normalizarPrioridad(String prioridad) {
        if (prioridad == null || prioridad.isBlank()) {
            return "MEDIA";
        }

        String valor = prioridad.trim().toUpperCase();
        if (!PRIORIDADES_VALIDAS.contains(valor)) {
            throw new IllegalArgumentException("Prioridad no valida");
        }

        return valor;
    }

    private String generarCodigoIncidencia() {
        long total = incidenciaRepository.countByEstadoTrue() + 1;
        return String.format("INC-%04d", total);
    }

    private void publicarNotificacionIncidencia(Incidencia incidencia) {
        if (incidencia.getIdUsuarioConductor() == null) {
            return;
        }

        String mensaje = "Se registro una incidencia "
                + incidencia.getTipoIncidencia()
                + " en el recorrido "
                + incidencia.getCodigoRecorrido();

        eventPublisher.publishEvent(new SeguimientoNotificacionEvent(
                "incidencia:" + incidencia.getIdIncidencia() + ":REGISTRADA",
                incidencia.getIdUsuarioConductor().toString(),
                null,
                incidencia.getIdRecorrido().toString(),
                incidencia.getCodigoIncidencia(),
                "Incidencia registrada",
                mensaje,
                "INCIDENCIA_REGISTRADA",
                "SISTEMA"
        ));
    }

    private IncidenciaResponse toResponse(Incidencia incidencia) {
        return new IncidenciaResponse(
                incidencia.getIdIncidencia(),
                incidencia.getCodigoIncidencia(),
                incidencia.getIdRecorrido(),
                incidencia.getCodigoRecorrido(),
                incidencia.getIdConductor(),
                incidencia.getNombreConductor(),
                incidencia.getReportadoPor(),
                incidencia.getUsernameReportador(),
                incidencia.getTipoIncidencia(),
                incidencia.getDescripcion(),
                incidencia.getPrioridad(),
                incidencia.getEstadoIncidencia(),
                incidencia.getFechaHora(),
                incidencia.getFechaCierre(),
                incidencia.getSolucion(),
                incidencia.getEstado()
        );
    }
}
