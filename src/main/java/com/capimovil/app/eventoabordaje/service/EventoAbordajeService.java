package com.capimovil.app.eventoabordaje.service;

import com.capimovil.app.eventoabordaje.domain.EventoAbordaje;
import com.capimovil.app.eventoabordaje.dto.EventoAbordajeRequest;
import com.capimovil.app.eventoabordaje.dto.EventoAbordajeResponse;
import com.capimovil.app.eventoabordaje.repository.EventoAbordajeRepository;
import com.capimovil.app.integration.notificaciones.SeguimientoNotificacionEvent;
import com.capimovil.app.integration.transporte.TransporteServiceClient;
import com.capimovil.app.integration.transporte.dto.ParaderoSnapshot;
import com.capimovil.app.integration.transporte.dto.RutaEstudianteSnapshot;
import com.capimovil.app.integration.usuarios.UsuariosServiceClient;
import com.capimovil.app.integration.usuarios.dto.EstudianteSnapshot;
import com.capimovil.app.integration.usuarios.dto.PadreSnapshot;
import com.capimovil.app.auth.security.SeguimientoJwtPrincipal;
import com.capimovil.app.recorrido.domain.Recorrido;
import com.capimovil.app.recorrido.repository.RecorridoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class EventoAbordajeService {

    private static final Set<String> TIPOS_VALIDOS = Set.of("SUBIDA", "BAJADA");

    private final EventoAbordajeRepository eventoRepository;
    private final RecorridoRepository recorridoRepository;
    private final TransporteServiceClient transporteServiceClient;
    private final UsuariosServiceClient usuariosServiceClient;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional(readOnly = true)
    public List<EventoAbordajeResponse> listarPorRecorrido(UUID idRecorrido) {
        return eventoRepository.findByIdRecorridoOrderByFechaHoraAsc(idRecorrido)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EventoAbordajeResponse> listarPorEstudiante(UUID idEstudiante) {
        return eventoRepository.findByIdEstudianteOrderByFechaHoraDesc(idEstudiante)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public EventoAbordajeResponse registrar(EventoAbordajeRequest request, SeguimientoJwtPrincipal principal) {
        String tipoEvento = normalizarTipoEvento(request.tipoEvento());

        Recorrido recorrido = recorridoRepository.findByIdRecorridoAndFechaEliminacionIsNull(request.idRecorrido())
                .orElseThrow(() -> new IllegalArgumentException("Recorrido no encontrado"));

        if (!"EN_CURSO".equals(recorrido.getEstadoRecorrido())) {
            throw new IllegalArgumentException("Solo se pueden registrar abordajes en recorridos EN_CURSO");
        }

        EstudianteSnapshot estudiante = usuariosServiceClient.obtenerEstudiante(request.idEstudiante());

        validarEstudianteAsignadoARuta(recorrido.getIdRuta(), estudiante.idEstudiante());
        validarSecuenciaEventos(recorrido.getIdRecorrido(), estudiante.idEstudiante(), tipoEvento);

        ParaderoSnapshot paradero = obtenerParadero(request.idParadero(), recorrido.getIdRuta());

        EventoAbordaje evento = EventoAbordaje.builder()
                .idRecorrido(recorrido.getIdRecorrido())
                .codigoRecorrido(recorrido.getCodigoRecorrido())
                .codigoEvento(generarCodigoEvento())
                .idEstudiante(estudiante.idEstudiante())
                .codigoEstudiante(estudiante.codigoEstudiante())
                .nombreEstudiante(nombreCompleto(estudiante.nombres(), estudiante.apellidoPaterno(), estudiante.apellidoMaterno()))
                .idParadero(paradero != null ? paradero.idParadero() : null)
                .nombreParadero(paradero != null ? paradero.nombre() : null)
                .idUsuarioRegistradoPor(principal != null ? principal.usuarioId() : null)
                .usernameRegistrador(principal != null ? principal.username() : null)
                .tipoEvento(tipoEvento)
                .observacion(limpiarTexto(request.observacion()))
                .estado(true)
                .build();

        EventoAbordaje guardado = eventoRepository.save(evento);

        publicarNotificacionAbordaje(guardado, estudiante);
        return toResponse(guardado);
    }

    private void validarEstudianteAsignadoARuta(UUID idRuta, UUID idEstudiante) {
        boolean asignado = transporteServiceClient.listarEstudiantesPorRuta(idRuta)
                .stream()
                .anyMatch(registro -> idEstudiante.equals(registro.idEstudiante())
                        && (registro.estadoAsignacion() == null
                        || "ACTIVO".equalsIgnoreCase(registro.estadoAsignacion())));

        if (!asignado) {
            throw new IllegalArgumentException("El estudiante no esta asignado a la ruta de este recorrido");
        }
    }

    private void validarSecuenciaEventos(UUID idRecorrido, UUID idEstudiante, String tipoEventoNuevo) {
        var ultimoEventoOpt = eventoRepository
                .findTopByIdRecorridoAndIdEstudianteOrderByFechaHoraDesc(idRecorrido, idEstudiante);

        if (ultimoEventoOpt.isEmpty()) {
            if ("BAJADA".equals(tipoEventoNuevo)) {
                throw new IllegalArgumentException("No se puede registrar BAJADA sin una SUBIDA previa");
            }
            return;
        }

        EventoAbordaje ultimoEvento = ultimoEventoOpt.get();
        String ultimoTipo = ultimoEvento.getTipoEvento();

        if (ultimoTipo.equals(tipoEventoNuevo)) {
            throw new IllegalArgumentException("No se puede registrar dos eventos consecutivos iguales");
        }

        if ("SUBIDA".equals(ultimoTipo) && !"BAJADA".equals(tipoEventoNuevo)) {
            throw new IllegalArgumentException("Despues de SUBIDA debe registrarse BAJADA");
        }

        if ("BAJADA".equals(ultimoTipo)) {
            throw new IllegalArgumentException("El estudiante ya completo SUBIDA y BAJADA en este recorrido");
        }
    }

    private ParaderoSnapshot obtenerParadero(UUID idParadero, UUID idRuta) {
        if (idParadero == null) {
            return null;
        }

        return transporteServiceClient.listarParaderosPorRuta(idRuta)
                .stream()
                .filter(paradero -> idParadero.equals(paradero.idParadero()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Paradero no encontrado"));
    }

    private String normalizarTipoEvento(String tipoEvento) {
        if (tipoEvento == null || tipoEvento.isBlank()) {
            throw new IllegalArgumentException("El tipo de evento es obligatorio");
        }

        String tipo = tipoEvento.trim().toUpperCase();
        if (!TIPOS_VALIDOS.contains(tipo)) {
            throw new IllegalArgumentException("Tipo de evento no valido. Use SUBIDA o BAJADA");
        }
        return tipo;
    }

    private String limpiarTexto(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }

    private String nombreCompleto(String nombres, String apellidoPaterno, String apellidoMaterno) {
        return String.join(" ", List.of(nombres, apellidoPaterno, apellidoMaterno))
                .trim()
                .replaceAll("\\s+", " ");
    }

    private EventoAbordajeResponse toResponse(EventoAbordaje evento) {
        return new EventoAbordajeResponse(
                evento.getIdEvento(),
                evento.getCodigoEvento(),
                evento.getIdRecorrido(),
                evento.getCodigoRecorrido(),
                evento.getIdEstudiante(),
                evento.getNombreEstudiante(),
                evento.getIdParadero(),
                evento.getNombreParadero(),
                evento.getIdUsuarioRegistradoPor(),
                evento.getUsernameRegistrador(),
                evento.getTipoEvento(),
                evento.getFechaHora(),
                evento.getObservacion()
        );
    }

    private String generarCodigoEvento() {
        long total = eventoRepository.count() + 1;
        return String.format("EAB-%04d", total);
    }

    private void publicarNotificacionAbordaje(EventoAbordaje evento, EstudianteSnapshot estudiante) {
        if (estudiante.idPadre() == null) {
            return;
        }

        try {
            PadreSnapshot padre = usuariosServiceClient.obtenerPadre(estudiante.idPadre());
            if (padre == null || padre.idUsuario() == null) {
                return;
            }

            String titulo = "Evento de abordaje: " + evento.getTipoEvento();
            String mensaje = "Se registro " + evento.getTipoEvento()
                    + " para el estudiante " + evento.getNombreEstudiante();

            eventPublisher.publishEvent(new SeguimientoNotificacionEvent(
                    "evento-abordaje:" + evento.getIdEvento(),
                    padre.idUsuario().toString(),
                    estudiante.idEstudiante().toString(),
                    evento.getIdRecorrido().toString(),
                    evento.getCodigoRecorrido() + "-" + evento.getTipoEvento(),
                    titulo,
                    mensaje,
                    evento.getTipoEvento(),
                    "SISTEMA"
            ));
        } catch (RuntimeException ex) {
            log.warn("No fue posible preparar la notificacion de abordaje. evento={} detalle={}",
                    evento.getIdEvento(), ex.getMessage());
        }
    }
}
