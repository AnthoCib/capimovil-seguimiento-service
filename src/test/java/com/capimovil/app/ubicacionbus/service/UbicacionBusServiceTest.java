package com.capimovil.app.ubicacionbus.service;

import com.capimovil.app.recorrido.domain.Recorrido;
import com.capimovil.app.recorrido.repository.RecorridoRepository;
import com.capimovil.app.ubicacionbus.domain.UbicacionBus;
import com.capimovil.app.ubicacionbus.dto.UbicacionBusRequest;
import com.capimovil.app.ubicacionbus.repository.UbicacionBusRepository;
import org.junit.jupiter.api.Test;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.PrecisionModel;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class UbicacionBusServiceTest {

    private final UbicacionBusRepository ubicacionBusRepository =
            mock(UbicacionBusRepository.class);

    private final RecorridoRepository recorridoRepository =
            mock(RecorridoRepository.class);

    private final GeometryFactory geometryFactory =
            new GeometryFactory(
                    new PrecisionModel(),
                    4326
            );

    private final UbicacionBusService service =
            new UbicacionBusService(
                    ubicacionBusRepository,
                    recorridoRepository,
                    geometryFactory
            );

    @Test
    void registrarUbicacionEnRecorridoEnCurso() {

        UUID idRecorrido = UUID.randomUUID();

        Recorrido recorrido = Recorrido.builder()
                .idRecorrido(idRecorrido)
                .idRuta(UUID.randomUUID())
                .codigoRuta("R-001")
                .nombreRuta("Ruta Norte")
                .idBus(UUID.randomUUID())
                .codigoBus("BUS-001")
                .placaBus("ABC-123")
                .idConductor(UUID.randomUUID())
                .idUsuarioConductor(UUID.randomUUID())
                .codigoConductor("COND-001")
                .nombreConductor("Juan Perez")
                .codigoRecorrido("REC-0001")
                .fecha(LocalDate.now())
                .horaInicioProgramada(LocalTime.of(7, 0))
                .horaFinProgramada(LocalTime.of(8, 0))
                .estadoRecorrido("EN_CURSO")
                .estado(true)
                .build();

        when(
                recorridoRepository
                        .findByIdRecorridoAndFechaEliminacionIsNull(
                                idRecorrido
                        )
        ).thenReturn(Optional.of(recorrido));

        when(
                ubicacionBusRepository.countByEstadoTrue()
        ).thenReturn(0L);

        when(
                ubicacionBusRepository.save(
                        any(UbicacionBus.class)
                )
        ).thenAnswer(invocation -> {

            UbicacionBus ubicacion =
                    invocation.getArgument(0);

            // Simula lo que ejecutaría JPA antes del INSERT.
            ubicacion.prePersist();

            return ubicacion;
        });

        UbicacionBusRequest request =
                new UbicacionBusRequest(
                        idRecorrido,
                        new BigDecimal("1.23456789"),
                        new BigDecimal("-77.12345678"),
                        new BigDecimal("12.50"),
                        new BigDecimal("3.00"),
                        "GPS"
                );

        var response = service.registrar(request);

        assertNotNull(response);
        assertNotNull(response.idUbicacion());

        assertEquals(
                idRecorrido,
                response.idRecorrido()
        );

        assertEquals(
                "GPS",
                response.fuente()
        );

        assertEquals(
                "UBI-0001",
                response.codigoUbicacion()
        );

        assertEquals(
                new BigDecimal("1.23456789"),
                response.latitud()
        );

        assertEquals(
                new BigDecimal("-77.12345678"),
                response.longitud()
        );

        /*
         * Captura la entidad enviada al repositorio para comprobar
         * que el Point de PostGIS se creó correctamente.
         */
        ArgumentCaptor<UbicacionBus> captor =
                ArgumentCaptor.forClass(
                        UbicacionBus.class
                );

        verify(
                ubicacionBusRepository
        ).save(captor.capture());

        UbicacionBus ubicacionGuardada =
                captor.getValue();

        assertNotNull(
                ubicacionGuardada.getUbicacion()
        );

        assertEquals(
                4326,
                ubicacionGuardada
                        .getUbicacion()
                        .getSRID()
        );

        // X representa longitud.
        assertEquals(
                -77.12345678,
                ubicacionGuardada
                        .getUbicacion()
                        .getX(),
                0.00000001
        );

        // Y representa latitud.
        assertEquals(
                1.23456789,
                ubicacionGuardada
                        .getUbicacion()
                        .getY(),
                0.00000001
        );

        verify(
                recorridoRepository
        ).findByIdRecorridoAndFechaEliminacionIsNull(
                idRecorrido
        );

        verify(
                ubicacionBusRepository
        ).countByEstadoTrue();

        verify(
                ubicacionBusRepository
        ).save(any(UbicacionBus.class));
    }
}