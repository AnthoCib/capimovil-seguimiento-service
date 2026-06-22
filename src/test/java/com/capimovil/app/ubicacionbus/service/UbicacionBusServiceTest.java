package com.capimovil.app.ubicacionbus.service;

import com.capimovil.app.recorrido.domain.Recorrido;
import com.capimovil.app.recorrido.repository.RecorridoRepository;
import com.capimovil.app.ubicacionbus.domain.UbicacionBus;
import com.capimovil.app.ubicacionbus.dto.UbicacionBusRequest;
import com.capimovil.app.ubicacionbus.repository.UbicacionBusRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class UbicacionBusServiceTest {

    private final UbicacionBusRepository ubicacionBusRepository = mock(UbicacionBusRepository.class);
    private final RecorridoRepository recorridoRepository = mock(RecorridoRepository.class);
    private final UbicacionBusService service = new UbicacionBusService(ubicacionBusRepository, recorridoRepository);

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

        when(recorridoRepository.findByIdRecorridoAndFechaEliminacionIsNull(idRecorrido)).thenReturn(Optional.of(recorrido));
        when(ubicacionBusRepository.save(any(UbicacionBus.class))).thenAnswer(invocation -> {
            UbicacionBus ubicacion = invocation.getArgument(0);
            if (ubicacion.getIdUbicacion() == null) {
                ubicacion.setIdUbicacion(UUID.randomUUID());
            }
            if (ubicacion.getCodigoUbicacion() == null) {
                ubicacion.setCodigoUbicacion("UBI-0001");
            }
            return ubicacion;
        });
        when(ubicacionBusRepository.countByEstadoTrue()).thenReturn(0L);

        var response = service.registrar(new UbicacionBusRequest(
                idRecorrido,
                new BigDecimal("1.23456789"),
                new BigDecimal("-77.12345678"),
                new BigDecimal("12.5"),
                new BigDecimal("3.0"),
                "GPS"
        ));

        assertEquals(idRecorrido, response.idRecorrido());
        assertEquals("GPS", response.fuente());
        assertNotNull(response.idUbicacion());
        assertEquals("UBI-0001", response.codigoUbicacion());
    }
}
