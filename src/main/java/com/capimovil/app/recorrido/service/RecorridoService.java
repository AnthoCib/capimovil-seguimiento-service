package com.capimovil.app.recorrido.service;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.capimovil.app.integration.notificaciones.SeguimientoNotificacionEvent;
import com.capimovil.app.integration.transporte.TransporteServiceClient;
import com.capimovil.app.integration.transporte.dto.BusSnapshot;
import com.capimovil.app.integration.transporte.dto.RutaSnapshot;
import com.capimovil.app.integration.usuarios.UsuariosServiceClient;
import com.capimovil.app.recorrido.domain.Recorrido;
import com.capimovil.app.recorrido.dto.ColegioRutaResponse;
import com.capimovil.app.recorrido.dto.RecorridoActualMobileResponse;
import com.capimovil.app.recorrido.dto.RecorridoRequest;
import com.capimovil.app.recorrido.dto.RecorridoResponse;
import com.capimovil.app.recorrido.repository.RecorridoRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RecorridoService {

    private final RecorridoRepository recorridoRepository;
    private final TransporteServiceClient transporteServiceClient;
    private final UsuariosServiceClient usuariosServiceClient;
    private final ApplicationEventPublisher eventPublisher;

    private static final ZoneId ZONA_LIMA =
            ZoneId.of("America/Lima");
    
    @Transactional(readOnly = true)
    public List<RecorridoResponse> listar() {
        return recorridoRepository.findByFechaEliminacionIsNullOrderByFechaCreacionDesc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public RecorridoResponse buscarPorId(UUID idRecorrido) {
        return toResponse(obtenerRecorridoActivo(idRecorrido));
    }

    @Transactional
    public RecorridoResponse registrar(RecorridoRequest request) {
        validarHorasProgramadas(request);

        RutaSnapshot ruta = transporteServiceClient.obtenerRuta(request.idRuta());
        if (!Boolean.TRUE.equals(ruta.estado())) {
            throw new IllegalArgumentException("La ruta no esta activa");
        }

        BusSnapshot bus = transporteServiceClient.obtenerBus(request.idBus());
        if (!Boolean.TRUE.equals(bus.estado())) {
            throw new IllegalArgumentException("El bus no esta activo");
        }

        var conductor = usuariosServiceClient.obtenerConductor(request.idConductor());

        Recorrido recorrido = Recorrido.builder()
                .idRuta(ruta.idRuta())
                .codigoRuta(ruta.codigoRuta())
                .nombreRuta(ruta.nombre())
                .idBus(bus.idBus())
                .codigoBus(bus.codigoBus())
                .placaBus(bus.placa())
                .idConductor(conductor.idConductor())
                .idUsuarioConductor(conductor.idUsuario())
                .codigoConductor(conductor.codigoConductor())
                .nombreConductor(nombreCompleto(conductor.nombres(), conductor.apellidoPaterno(), conductor.apellidoMaterno()))
                .codigoRecorrido(generarCodigoRecorrido())
                .fecha(request.fecha())
                .horaInicioProgramada(request.horaInicioProgramada() != null ? request.horaInicioProgramada() : ruta.horaInicio())
                .horaFinProgramada(request.horaFinProgramada() != null ? request.horaFinProgramada() : ruta.horaFin())
                .estadoRecorrido("PROGRAMADO")
                .observaciones(limpiarTexto(request.observaciones()))
                .estado(true)
                .build();

        return toResponse(recorridoRepository.save(recorrido));
    }

    @Transactional
    public RecorridoResponse iniciar(UUID idRecorrido) {
        Recorrido recorrido = obtenerRecorridoActivo(idRecorrido);

        if (!"PROGRAMADO".equals(recorrido.getEstadoRecorrido())) {
            throw new IllegalArgumentException(
                    "Solo se pueden iniciar recorridos en estado PROGRAMADO"
            );
        }

        if (recorridoRepository
                .existsByIdUsuarioConductorAndEstadoRecorridoAndFechaEliminacionIsNull(
                        recorrido.getIdUsuarioConductor(),
                        "EN_CURSO"
                )) {
            throw new IllegalArgumentException(
                    "El conductor ya tiene un recorrido EN_CURSO"
            );
        }

        if (recorridoRepository
                .existsByIdBusAndEstadoRecorridoAndFechaEliminacionIsNull(
                        recorrido.getIdBus(),
                        "EN_CURSO"
                )) {
            throw new IllegalArgumentException(
                    "El bus ya tiene un recorrido EN_CURSO"
            );
        }

        recorrido.setEstadoRecorrido("EN_CURSO");

        if (recorrido.getHoraInicioReal() == null) {
            recorrido.setHoraInicioReal(
                    OffsetDateTime.now(ZONA_LIMA)
            );
        }

        Recorrido guardado =
                recorridoRepository.save(recorrido);

        publicarNotificacionRecorrido(
                guardado,
                "RECORRIDO_INICIADO"
        );

        return toResponse(guardado);
    }

    @Transactional
    public RecorridoResponse finalizar(UUID idRecorrido) {
        Recorrido recorrido = obtenerRecorridoActivo(idRecorrido);

        if (!"EN_CURSO".equals(recorrido.getEstadoRecorrido())) {
            throw new IllegalArgumentException(
                    "Solo se pueden finalizar recorridos EN_CURSO"
            );
        }

        recorrido.setEstadoRecorrido("FINALIZADO");

        if (recorrido.getHoraFinReal() == null) {
            recorrido.setHoraFinReal(
                    OffsetDateTime.now(ZONA_LIMA)
            );
        }

        Recorrido guardado =
                recorridoRepository.save(recorrido);

        publicarNotificacionRecorrido(
                guardado,
                "RECORRIDO_FINALIZADO"
        );

        return toResponse(guardado);
    }
    @Transactional
    public RecorridoResponse cancelar(UUID idRecorrido) {
        Recorrido recorrido = obtenerRecorridoActivo(idRecorrido);

        if ("FINALIZADO".equals(recorrido.getEstadoRecorrido())) {
            throw new IllegalArgumentException("No se puede cancelar un recorrido FINALIZADO");
        }

        if ("EN_CURSO".equals(recorrido.getEstadoRecorrido())) {
            throw new IllegalArgumentException("No se puede cancelar un recorrido EN_CURSO. Primero debe finalizarse");
        }

        recorrido.setEstadoRecorrido("CANCELADO");
        recorrido.setEstado(false);
        return toResponse(recorridoRepository.save(recorrido));
    }

    @Transactional
    public void eliminar(UUID idRecorrido) {
        Recorrido recorrido =
                obtenerRecorridoActivo(idRecorrido);

        if ("EN_CURSO".equals(recorrido.getEstadoRecorrido())) {
            throw new IllegalArgumentException(
                    "No se puede eliminar un recorrido EN_CURSO"
            );
        }

        recorrido.setEstado(false);
        recorrido.setFechaEliminacion(
                OffsetDateTime.now(ZONA_LIMA)
        );

        recorridoRepository.save(recorrido);
    }

    @Transactional(readOnly = true)
    public RecorridoActualMobileResponse obtenerRecorridoActualPorUsuarioConductor(
            UUID idUsuario
    ) {
        if (idUsuario == null) {
            throw new IllegalArgumentException(
                    "El identificador del usuario conductor es obligatorio"
            );
        }

        LocalDate fechaActual = LocalDate.now(ZONA_LIMA);

        Recorrido recorrido = recorridoRepository
                // Primero busca si el conductor ya tiene un recorrido en curso
                .findFirstByIdUsuarioConductorAndEstadoTrueAndFechaEliminacionIsNullAndEstadoRecorridoOrderByFechaDescHoraInicioProgramadaDesc(
                        idUsuario,
                        "EN_CURSO"
                )
                // Si no hay uno en curso, busca el programado para hoy en Lima
                .or(() -> recorridoRepository
                        .findFirstByIdUsuarioConductorAndEstadoTrueAndFechaEliminacionIsNullAndEstadoRecorridoAndFechaOrderByHoraInicioProgramadaAsc(
                                idUsuario,
                                "PROGRAMADO",
                                fechaActual
                        )
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No existe recorrido activo para el conductor en la fecha "
                                + fechaActual
                ));

        return new RecorridoActualMobileResponse(
                recorrido.getIdRecorrido(),
                recorrido.getCodigoRecorrido(),
                recorrido.getIdRuta(),
                recorrido.getNombreRuta(),
                recorrido.getIdBus(),
                recorrido.getPlacaBus(),
                recorrido.getIdConductor(),
                recorrido.getNombreConductor(),
                recorrido.getFecha(),
                recorrido.getHoraInicioProgramada(),
                recorrido.getHoraFinProgramada(),
                recorrido.getHoraInicioReal(),
                recorrido.getHoraFinReal(),
                recorrido.getEstadoRecorrido()
        );
    }

    @Transactional(readOnly = true)
    public List<ColegioRutaResponse> listarColegiosDeRuta(UUID idRuta) {
        RutaSnapshot ruta = transporteServiceClient.obtenerRuta(idRuta);
        if (ruta.colegios() == null) {
            return List.of();
        }
        return ruta.colegios().stream()
                .map(c -> new ColegioRutaResponse(c.idColegio(), c.codigoColegio(), c.nombre()))
                .toList();
    }

    private Recorrido obtenerRecorridoActivo(UUID idRecorrido) {
        return recorridoRepository.findByIdRecorridoAndFechaEliminacionIsNull(idRecorrido)
                .orElseThrow(() -> new IllegalArgumentException("Recorrido no encontrado"));
    }

    private void validarHorasProgramadas(RecorridoRequest request) {
        if (request.horaInicioProgramada() != null
                && request.horaFinProgramada() != null
                && !request.horaInicioProgramada().isBefore(request.horaFinProgramada())) {
            throw new IllegalArgumentException("La hora programada de inicio debe ser menor que la hora programada de fin");
        }
    }

    private RecorridoResponse toResponse(Recorrido recorrido) {
        List<ColegioRutaResponse> colegios = listarColegiosDeRuta(recorrido.getIdRuta());

        return new RecorridoResponse(
                recorrido.getIdRecorrido(),
                recorrido.getCodigoRecorrido(),
                recorrido.getIdRuta(),
                recorrido.getNombreRuta(),
                colegios,
                recorrido.getIdBus(),
                recorrido.getPlacaBus(),
                recorrido.getIdConductor(),
                recorrido.getNombreConductor(),
                recorrido.getFecha(),
                recorrido.getHoraInicioProgramada(),
                recorrido.getHoraFinProgramada(),
                recorrido.getHoraInicioReal(),
                recorrido.getHoraFinReal(),
                recorrido.getEstadoRecorrido(),
                recorrido.getObservaciones(),
                recorrido.getEstado()
        );
    }

    private String generarCodigoRecorrido() {
        long total = recorridoRepository.countByFechaEliminacionIsNull() + 1;
        return String.format("REC-%04d", total);
    }

    private String limpiarTexto(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }

    private String nombreCompleto(String nombres, String apellidoPaterno, String apellidoMaterno) {
        return String.join(" ", List.of(nombres, apellidoPaterno, apellidoMaterno))
                .trim()
                .replaceAll("\\s+", " ");
    }

    private void publicarNotificacionRecorrido(Recorrido recorrido, String tipoNotificacion) {
        if (recorrido.getIdUsuarioConductor() == null) {
            return;
        }

        boolean iniciado = "RECORRIDO_INICIADO".equals(tipoNotificacion);
        String titulo = iniciado ? "Recorrido iniciado" : "Recorrido finalizado";
        String mensaje = iniciado
                ? "Se inicio el recorrido " + recorrido.getCodigoRecorrido()
                : "Se finalizo el recorrido " + recorrido.getCodigoRecorrido();

        eventPublisher.publishEvent(new SeguimientoNotificacionEvent(
                "recorrido:" + recorrido.getIdRecorrido() + ":" + tipoNotificacion,
                recorrido.getIdUsuarioConductor().toString(),
                null,
                recorrido.getIdRecorrido().toString(),
                recorrido.getCodigoRecorrido() + "-" + tipoNotificacion,
                titulo,
                mensaje,
                tipoNotificacion,
                "SISTEMA"
        ));
    }

    @Transactional(readOnly = true)
    public List<RecorridoResponse> listarRecorridosActivosParaRuta(UUID idRuta) {
        return recorridoRepository.findByFechaEliminacionIsNullOrderByFechaCreacionDesc()
                .stream()
                .filter(recorrido -> idRuta.equals(recorrido.getIdRuta()))
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public Recorrido obtenerRecorridoPorId(UUID idRecorrido) {
        return obtenerRecorridoActivo(idRecorrido);
    }
}
