package com.capimovil.app.ubicacionbus.service;

import com.capimovil.app.recorrido.domain.Recorrido;
import com.capimovil.app.recorrido.repository.RecorridoRepository;
import com.capimovil.app.ubicacionbus.domain.UbicacionBus;
import com.capimovil.app.ubicacionbus.dto.UbicacionBusRequest;
import com.capimovil.app.ubicacionbus.dto.UbicacionBusResponse;
import com.capimovil.app.ubicacionbus.repository.UbicacionBusRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UbicacionBusService {

    private static final Set<String> FUENTES_VALIDAS = Set.of("GPS", "MANUAL", "API");

    private final UbicacionBusRepository ubicacionBusRepository;
    private final RecorridoRepository recorridoRepository;

    @Transactional
    public UbicacionBusResponse registrar(UbicacionBusRequest request) {
        Recorrido recorrido = recorridoRepository.findByIdRecorridoAndFechaEliminacionIsNull(request.idRecorrido())
                .orElseThrow(() -> new IllegalArgumentException("Recorrido no encontrado"));

        if (!"EN_CURSO".equalsIgnoreCase(recorrido.getEstadoRecorrido())) {
            throw new IllegalArgumentException("Solo se puede registrar ubicacion GPS para recorridos EN_CURSO");
        }

        String fuente = normalizarFuente(request.fuente());

        UbicacionBus ubicacionBus = UbicacionBus.builder()
                .idRecorrido(request.idRecorrido())
                .codigoUbicacion(generarCodigoUbicacion())
                .latitud(request.latitud())
                .longitud(request.longitud())
                .velocidad(request.velocidad())
                .precisionMetros(request.precisionMetros())
                .fuente(fuente)
                .fechaHora(OffsetDateTime.now())
                .estado(true)
                .build();

        return toResponse(ubicacionBusRepository.save(ubicacionBus));
    }

    @Transactional(readOnly = true)
    public UbicacionBusResponse obtenerUltimaPorRecorrido(UUID idRecorrido) {
        return ubicacionBusRepository.findFirstByIdRecorridoAndEstadoTrueOrderByFechaHoraDesc(idRecorrido)
                .map(this::toResponse)
                .orElseThrow(() -> new IllegalArgumentException("No hay ubicaciones registradas para este recorrido"));
    }

    @Transactional(readOnly = true)
    public List<UbicacionBusResponse> listarPorRecorrido(UUID idRecorrido) {
        return ubicacionBusRepository.findByIdRecorridoAndEstadoTrueOrderByFechaHoraDesc(idRecorrido)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private String generarCodigoUbicacion() {
        long total = ubicacionBusRepository.countByEstadoTrue() + 1;
        return String.format("UBI-%04d", total);
    }

    private String normalizarFuente(String fuente) {
        if (fuente == null || fuente.isBlank()) {
            return "GPS";
        }

        String valor = fuente.trim().toUpperCase();
        if (!FUENTES_VALIDAS.contains(valor)) {
            throw new IllegalArgumentException("Fuente no valida. Use GPS, MANUAL o API");
        }

        return valor;
    }

    private UbicacionBusResponse toResponse(UbicacionBus ubicacionBus) {
        return new UbicacionBusResponse(
                ubicacionBus.getIdUbicacion(),
                ubicacionBus.getCodigoUbicacion(),
                ubicacionBus.getIdRecorrido(),
                ubicacionBus.getLatitud(),
                ubicacionBus.getLongitud(),
                ubicacionBus.getVelocidad(),
                ubicacionBus.getPrecisionMetros(),
                ubicacionBus.getFuente(),
                ubicacionBus.getFechaHora()
        );
    }
}
