package com.capimovil.app.recorrido.service;

import com.capimovil.app.integration.transporte.TransporteServiceClient;
import com.capimovil.app.integration.transporte.dto.BusSnapshot;
import com.capimovil.app.integration.transporte.dto.ColegioRutaSnapshot;
import com.capimovil.app.integration.transporte.dto.RutaSnapshot;
import com.capimovil.app.integration.usuarios.UsuariosServiceClient;
import com.capimovil.app.integration.usuarios.dto.ConductorSnapshot;
import com.capimovil.app.recorrido.domain.Recorrido;
import com.capimovil.app.recorrido.dto.RecorridoRequest;
import com.capimovil.app.recorrido.repository.RecorridoRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEventPublisher;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class RecorridoServiceTest {

    private final RecorridoRepository recorridoRepository = mock(RecorridoRepository.class);
    private final TransporteServiceClient transporteServiceClient = mock(TransporteServiceClient.class);
    private final UsuariosServiceClient usuariosServiceClient = mock(UsuariosServiceClient.class);
    private final ApplicationEventPublisher eventPublisher = mock(ApplicationEventPublisher.class);

    private final RecorridoService service = new RecorridoService(
            recorridoRepository,
            transporteServiceClient,
            usuariosServiceClient,
            eventPublisher
    );

    @Test
    void registrarRecorridoValido() {
        UUID idRuta = UUID.randomUUID();
        UUID idBus = UUID.randomUUID();
        UUID idConductor = UUID.randomUUID();
        UUID idUsuarioConductor = UUID.randomUUID();

        when(transporteServiceClient.obtenerRuta(idRuta)).thenReturn(new RutaSnapshot(
                idRuta,
                "R-001",
                "Ruta Norte",
                "Descripcion",
                "MANANA",
                LocalTime.of(7, 0),
                LocalTime.of(8, 0),
                "Inicio",
                "Fin",
                "ACTIVA",
                true,
                List.of(new ColegioRutaSnapshot(UUID.randomUUID(), "COL-01", "Colegio 1"))
        ));
        when(transporteServiceClient.obtenerBus(idBus)).thenReturn(new BusSnapshot(
                idBus,
                "BUS-001",
                "ABC-123",
                "Modelo X",
                "MARCAX",
                "ROJO",
                2020,
                45,
                "ACTIVO",
                true,
                null,
                null,
                true
        ));
        when(usuariosServiceClient.obtenerConductor(idConductor)).thenReturn(new ConductorSnapshot(
                idConductor,
                idUsuarioConductor,
                "COND-001",
                "Juan",
                "Perez",
                "Garcia",
                "12345678",
                "LIC-001",
                "987654321",
                "juan@example.com"
        ));
        when(recorridoRepository.save(any(Recorrido.class))).thenAnswer(invocation -> {
            Recorrido recorrido = invocation.getArgument(0);
            if (recorrido.getIdRecorrido() == null) {
                recorrido.setIdRecorrido(UUID.randomUUID());
            }
            return recorrido;
        });

        var response = service.registrar(new RecorridoRequest(
                idRuta,
                idBus,
                idConductor,
                LocalDate.now(),
                LocalTime.of(7, 0),
                LocalTime.of(8, 0),
                "Observacion"
        ));

        assertNotNull(response.idRecorrido());
        assertTrue(response.codigoRecorrido().startsWith("REC-"));
        assertEquals("PROGRAMADO", response.estadoRecorrido());
        verify(eventPublisher, never()).publishEvent(any());
    }

    @Test
    void finalizarRecorridoActualizaEstadoYNotifica() {
        UUID idRuta = UUID.randomUUID();
        UUID idBus = UUID.randomUUID();
        UUID idConductor = UUID.randomUUID();
        UUID idUsuarioConductor = UUID.randomUUID();
        UUID idRecorrido = UUID.randomUUID();

        Recorrido recorrido = Recorrido.builder()
                .idRecorrido(idRecorrido)
                .idRuta(idRuta)
                .codigoRuta("R-001")
                .nombreRuta("Ruta Norte")
                .idBus(idBus)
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
        when(transporteServiceClient.obtenerRuta(idRuta)).thenReturn(new RutaSnapshot(
                idRuta,
                "R-001",
                "Ruta Norte",
                "Descripcion",
                "MANANA",
                LocalTime.of(7, 0),
                LocalTime.of(8, 0),
                "Inicio",
                "Fin",
                "ACTIVA",
                true,
                List.of(new ColegioRutaSnapshot(UUID.randomUUID(), "COL-01", "Colegio 1"))
        ));
        when(recorridoRepository.save(any(Recorrido.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.finalizar(idRecorrido);

        assertEquals("FINALIZADO", response.estadoRecorrido());
        assertNotNull(response.horaFinReal());
        verify(eventPublisher, times(1)).publishEvent(any(Object.class));
    }

    @Test
    void iniciarRecorridoPublicaNotificacionYActualizaEstado() {
        UUID idRuta = UUID.randomUUID();
        UUID idBus = UUID.randomUUID();
        UUID idConductor = UUID.randomUUID();
        UUID idUsuarioConductor = UUID.randomUUID();
        UUID idRecorrido = UUID.randomUUID();

        Recorrido recorrido = Recorrido.builder()
                .idRecorrido(idRecorrido)
                .idRuta(idRuta)
                .codigoRuta("R-001")
                .nombreRuta("Ruta Norte")
                .idBus(idBus)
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
                .estadoRecorrido("PROGRAMADO")
                .estado(true)
                .build();

        when(recorridoRepository.findByIdRecorridoAndFechaEliminacionIsNull(idRecorrido)).thenReturn(Optional.of(recorrido));
        when(recorridoRepository.existsByIdUsuarioConductorAndEstadoRecorridoAndFechaEliminacionIsNull(idUsuarioConductor, "EN_CURSO"))
                .thenReturn(false);
        when(recorridoRepository.existsByIdBusAndEstadoRecorridoAndFechaEliminacionIsNull(idBus, "EN_CURSO"))
                .thenReturn(false);
        when(recorridoRepository.save(any(Recorrido.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(transporteServiceClient.obtenerRuta(idRuta)).thenReturn(new RutaSnapshot(
                idRuta,
                "R-001",
                "Ruta Norte",
                "Descripcion",
                "MANANA",
                LocalTime.of(7, 0),
                LocalTime.of(8, 0),
                "Inicio",
                "Fin",
                "ACTIVA",
                true,
                List.of(new ColegioRutaSnapshot(UUID.randomUUID(), "COL-01", "Colegio 1"))
        ));

        var response = service.iniciar(idRecorrido);

        assertEquals("EN_CURSO", response.estadoRecorrido());
        assertNotNull(response.horaInicioReal());

        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(eventPublisher, times(1)).publishEvent(captor.capture());
        assertTrue(captor.getValue().toString().contains("RECORRIDO_INICIADO"));
    }

    @Test
    void iniciarRecorridoRechazaConductorConOtroEnCurso() {
        UUID idRuta = UUID.randomUUID();
        UUID idBus = UUID.randomUUID();
        UUID idConductor = UUID.randomUUID();
        UUID idUsuarioConductor = UUID.randomUUID();
        UUID idRecorrido = UUID.randomUUID();

        Recorrido recorrido = Recorrido.builder()
                .idRecorrido(idRecorrido)
                .idRuta(idRuta)
                .codigoRuta("R-001")
                .nombreRuta("Ruta Norte")
                .idBus(idBus)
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
                .estadoRecorrido("PROGRAMADO")
                .estado(true)
                .build();

        when(recorridoRepository.findByIdRecorridoAndFechaEliminacionIsNull(idRecorrido)).thenReturn(Optional.of(recorrido));
        when(recorridoRepository.existsByIdUsuarioConductorAndEstadoRecorridoAndFechaEliminacionIsNull(idUsuarioConductor, "EN_CURSO"))
                .thenReturn(true);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> service.iniciar(idRecorrido));
        assertEquals("El conductor ya tiene un recorrido EN_CURSO", ex.getMessage());
    }
}
