package com.capimovil.app.incidencia.service;

import com.capimovil.app.auth.security.SeguimientoJwtPrincipal;
import com.capimovil.app.incidencia.domain.Incidencia;
import com.capimovil.app.incidencia.dto.IncidenciaRequest;
import com.capimovil.app.incidencia.repository.IncidenciaRepository;
import com.capimovil.app.recorrido.domain.Recorrido;
import com.capimovil.app.recorrido.repository.RecorridoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class IncidenciaServiceTest {

    private final IncidenciaRepository incidenciaRepository = mock(IncidenciaRepository.class);
    private final RecorridoRepository recorridoRepository = mock(RecorridoRepository.class);
    private final ApplicationEventPublisher eventPublisher = mock(ApplicationEventPublisher.class);

    private final IncidenciaService service = new IncidenciaService(
            incidenciaRepository,
            recorridoRepository,
            eventPublisher
    );

    @Test
    void registrarIncidenciaPublicaEvento() {
        UUID idRecorrido = UUID.randomUUID();
        UUID idConductor = UUID.randomUUID();
        UUID idUsuarioConductor = UUID.randomUUID();
        UUID idUsuarioReportador = UUID.randomUUID();

        Recorrido recorrido = Recorrido.builder()
                .idRecorrido(idRecorrido)
                .idRuta(UUID.randomUUID())
                .codigoRuta("R-001")
                .nombreRuta("Ruta Norte")
                .idBus(UUID.randomUUID())
                .codigoBus("BUS-001")
                .placaBus("ABC-123")
                .idConductor(idConductor)
                .idUsuarioConductor(idUsuarioConductor)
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
        when(incidenciaRepository.save(any(Incidencia.class))).thenAnswer(invocation -> {
            Incidencia incidencia = invocation.getArgument(0);
            if (incidencia.getIdIncidencia() == null) {
                incidencia.setIdIncidencia(UUID.randomUUID());
            }
            if (incidencia.getCodigoIncidencia() == null) {
                incidencia.setCodigoIncidencia("INC-0001");
            }
            return incidencia;
        });
        when(incidenciaRepository.countByEstadoTrue()).thenReturn(0L);

        var response = service.registrar(
                new IncidenciaRequest(idRecorrido, "RETRASO", "Tramo lento", "ALTA"),
                new SeguimientoJwtPrincipal(idUsuarioReportador, "admin", java.util.List.of("ROLE_ADMINISTRADOR"))
        );

        assertEquals("INC-0001", response.codigoIncidencia());
        assertEquals("PENDIENTE", response.estadoIncidencia());
        verify(eventPublisher, times(1)).publishEvent(any(Object.class));
    }
}
