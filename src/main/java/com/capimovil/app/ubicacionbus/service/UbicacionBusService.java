package com.capimovil.app.ubicacionbus.service;

import com.capimovil.app.recorrido.domain.Recorrido;
import com.capimovil.app.recorrido.repository.RecorridoRepository;
import com.capimovil.app.ubicacionbus.domain.UbicacionBus;
import com.capimovil.app.ubicacionbus.dto.UbicacionBusRequest;
import com.capimovil.app.ubicacionbus.dto.UbicacionBusResponse;
import com.capimovil.app.ubicacionbus.repository.UbicacionBusRepository;
import lombok.RequiredArgsConstructor;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UbicacionBusService {

    private static final Set<String> FUENTES_VALIDAS =
            Set.of("GPS", "MANUAL", "API");

    private static final BigDecimal LATITUD_MINIMA =
            BigDecimal.valueOf(-90);

    private static final BigDecimal LATITUD_MAXIMA =
            BigDecimal.valueOf(90);

    private static final BigDecimal LONGITUD_MINIMA =
            BigDecimal.valueOf(-180);

    private static final BigDecimal LONGITUD_MAXIMA =
            BigDecimal.valueOf(180);

    private static final BigDecimal CERO =
            BigDecimal.ZERO;

    private final UbicacionBusRepository ubicacionBusRepository;
    private final RecorridoRepository recorridoRepository;
    private final GeometryFactory geometryFactory;

    @Transactional
    public UbicacionBusResponse registrar(
            UbicacionBusRequest request
    ) {
        Recorrido recorrido = recorridoRepository
                .findByIdRecorridoAndFechaEliminacionIsNull(
                        request.idRecorrido()
                )
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Recorrido no encontrado"
                        )
                );

        if (!"EN_CURSO".equalsIgnoreCase(
                recorrido.getEstadoRecorrido()
        )) {
            throw new IllegalArgumentException(
                    "Solo se puede registrar ubicación GPS " +
                    "para recorridos EN_CURSO"
            );
        }

        validarCoordenadas(
                request.latitud(),
                request.longitud()
        );

        validarDatosGps(
                request.velocidad(),
                request.precisionMetros()
        );

        String fuente = normalizarFuente(
                request.fuente()
        );

        Point punto = crearPunto(
                request.latitud(),
                request.longitud()
        );

        UbicacionBus ubicacionBus = UbicacionBus.builder()
                .idRecorrido(request.idRecorrido())
                .codigoUbicacion(generarCodigoUbicacion())

                // Columnas tradicionales
                .latitud(request.latitud())
                .longitud(request.longitud())

                // Columna PostGIS
                .ubicacion(punto)

                .velocidad(request.velocidad())
                .precisionMetros(request.precisionMetros())
                .fuente(fuente)
                .fechaHora(OffsetDateTime.now())
                .estado(true)
                .build();

        UbicacionBus guardada =
                ubicacionBusRepository.save(ubicacionBus);

        return toResponse(guardada);
    }

    @Transactional(readOnly = true)
    public UbicacionBusResponse obtenerUltimaPorRecorrido(
            UUID idRecorrido
    ) {
        validarIdRecorrido(idRecorrido);

        return ubicacionBusRepository
                .findFirstByIdRecorridoAndEstadoTrueOrderByFechaHoraDesc(
                        idRecorrido
                )
                .map(this::toResponse)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "No hay ubicaciones registradas " +
                                "para este recorrido"
                        )
                );
    }

    @Transactional(readOnly = true)
    public List<UbicacionBusResponse> listarPorRecorrido(
            UUID idRecorrido
    ) {
        validarIdRecorrido(idRecorrido);

        return ubicacionBusRepository
                .findByIdRecorridoAndEstadoTrueOrderByFechaHoraDesc(
                        idRecorrido
                )
                .stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * Crea un POINT(longitud latitud) con SRID 4326.
     */
    private Point crearPunto(
            BigDecimal latitud,
            BigDecimal longitud
    ) {
        Point punto = geometryFactory.createPoint(
                new Coordinate(
                        longitud.doubleValue(),
                        latitud.doubleValue()
                )
        );

        punto.setSRID(4326);

        return punto;
    }

    private void validarCoordenadas(
            BigDecimal latitud,
            BigDecimal longitud
    ) {
        if (latitud == null || longitud == null) {
            throw new IllegalArgumentException(
                    "La latitud y longitud son obligatorias"
            );
        }

        boolean latitudInvalida =
                latitud.compareTo(LATITUD_MINIMA) < 0
                || latitud.compareTo(LATITUD_MAXIMA) > 0;

        if (latitudInvalida) {
            throw new IllegalArgumentException(
                    "La latitud debe estar entre -90 y 90"
            );
        }

        boolean longitudInvalida =
                longitud.compareTo(LONGITUD_MINIMA) < 0
                || longitud.compareTo(LONGITUD_MAXIMA) > 0;

        if (longitudInvalida) {
            throw new IllegalArgumentException(
                    "La longitud debe estar entre -180 y 180"
            );
        }
    }

    private void validarDatosGps(
            BigDecimal velocidad,
            BigDecimal precisionMetros
    ) {
        if (
            velocidad != null
            && velocidad.compareTo(CERO) < 0
        ) {
            throw new IllegalArgumentException(
                    "La velocidad no puede ser negativa"
            );
        }

        if (
            precisionMetros != null
            && precisionMetros.compareTo(CERO) < 0
        ) {
            throw new IllegalArgumentException(
                    "La precisión no puede ser negativa"
            );
        }
    }

    private void validarIdRecorrido(UUID idRecorrido) {
        if (idRecorrido == null) {
            throw new IllegalArgumentException(
                    "El recorrido es obligatorio"
            );
        }
    }

    private String normalizarFuente(String fuente) {
        if (fuente == null || fuente.isBlank()) {
            return "GPS";
        }

        String valor = fuente
                .trim()
                .toUpperCase();

        if (!FUENTES_VALIDAS.contains(valor)) {
            throw new IllegalArgumentException(
                    "Fuente no válida. Use GPS, MANUAL o API"
            );
        }

        return valor;
    }

    private String generarCodigoUbicacion() {
        long total =
                ubicacionBusRepository.countByEstadoTrue() + 1;

        return String.format(
                "UBI-%04d",
                total
        );
    }

    private UbicacionBusResponse toResponse(
            UbicacionBus ubicacionBus
    ) {
        Point punto = ubicacionBus.getUbicacion();

        /*
         * PostGIS pasa a ser la fuente principal.
         * Las columnas antiguas quedan como respaldo.
         */
        BigDecimal latitud = punto != null
                ? convertirCoordenada(punto.getY())
                : ubicacionBus.getLatitud();

        BigDecimal longitud = punto != null
                ? convertirCoordenada(punto.getX())
                : ubicacionBus.getLongitud();

        return new UbicacionBusResponse(
                ubicacionBus.getIdUbicacion(),
                ubicacionBus.getCodigoUbicacion(),
                ubicacionBus.getIdRecorrido(),
                latitud,
                longitud,
                ubicacionBus.getVelocidad(),
                ubicacionBus.getPrecisionMetros(),
                ubicacionBus.getFuente(),
                ubicacionBus.getFechaHora()
        );
    }

    private BigDecimal convertirCoordenada(double valor) {
        return BigDecimal
                .valueOf(valor)
                .setScale(8, RoundingMode.HALF_UP);
    }
}