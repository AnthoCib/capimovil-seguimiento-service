package com.capimovil.app.eventoabordaje.service;

import com.capimovil.app.auth.security.SeguimientoJwtPrincipal;
import com.capimovil.app.eventoabordaje.domain.EventoAbordaje;
import com.capimovil.app.eventoabordaje.dto.EventoAbordajeRequest;
import com.capimovil.app.eventoabordaje.dto.EventoAbordajeResponse;
import com.capimovil.app.eventoabordaje.repository.EventoAbordajeRepository;
import com.capimovil.app.integration.transporte.TransporteServiceClient;
import com.capimovil.app.integration.transporte.dto.ParaderoSnapshot;
import com.capimovil.app.integration.transporte.dto.RutaEstudianteSnapshot;
import com.capimovil.app.integration.usuarios.UsuariosServiceClient;
import com.capimovil.app.integration.usuarios.dto.EstudianteSnapshot;
import com.capimovil.app.integration.usuarios.dto.PadreSnapshot;
import com.capimovil.app.recorrido.domain.Recorrido;
import com.capimovil.app.recorrido.repository.RecorridoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class EventoAbordajeServiceTest {

    private final EventoAbordajeRepository eventoRepository = mock(EventoAbordajeRepository.class);
    private final RecorridoRepository recorridoRepository = mock(RecorridoRepository.class);
    private final TransporteServiceClient transporteServiceClient = mock(TransporteServiceClient.class);
    private final UsuariosServiceClient usuariosServiceClient = mock(UsuariosServiceClient.class);
    private final ApplicationEventPublisher eventPublisher = mock(ApplicationEventPublisher.class);

    private final EventoAbordajeService service = new EventoAbordajeService(
            eventoRepository,
            recorridoRepository,
            transporteServiceClient,
            usuariosServiceClient,
            eventPublisher
    );

    @Test
    void registrarSubidaExitosamente() {
        UUID idRecorrido = UUID.randomUUID();
        UUID idEstudiante = UUID.randomUUID();
        UUID idPadre = UUID.randomUUID();
        UUID idUsuarioPadre = UUID.randomUUID();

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
        when(usuariosServiceClient.obtenerEstudiante(idEstudiante)).thenReturn(new EstudianteSnapshot(
                idEstudiante,
                idPadre,
                UUID.randomUUID(),
                "EST-001",
                "Ana",
                "Lopez",
                "Garcia",
                "12345678",
                LocalDate.of(2015, 1, 1),
                "F",
                "5",
                "A",
                "Direccion",
                "ACTIVO",
                "Colegio Uno",
                "Maria Lopez"
        ));
        when(transporteServiceClient.listarEstudiantesPorRuta(recorrido.getIdRuta())).thenReturn(List.of(
                new RutaEstudianteSnapshot(
                        UUID.randomUUID(),
                        recorrido.getIdRuta(),
                        "Ruta Norte",
                        idEstudiante,
                        "Ana Lopez Garcia",
                        UUID.randomUUID(),
                        "Paradero Subida",
                        UUID.randomUUID(),
                        "Paradero Bajada",
                        LocalDate.now(),
                        null,
                        "ACTIVO"
                )
        ));
        when(transporteServiceClient.listarParaderosPorRuta(recorrido.getIdRuta())).thenReturn(List.of(
                new ParaderoSnapshot(
                        UUID.randomUUID(),
                        recorrido.getIdRuta(),
                        "Ruta Norte",
                        "PAR-001",
                        "Paradero Subida",
                        "Direccion",
                        1,
                        LocalTime.of(7, 15),
                        true
                )
        ));
        when(usuariosServiceClient.obtenerPadre(idPadre)).thenReturn(new PadreSnapshot(
                idPadre,
                idUsuarioPadre,
                "PAD-001",
                "Maria",
                "Lopez",
                "Garcia",
                "87654321",
                "999999999",
                "maria@example.com"
        ));
        when(eventoRepository.findTopByIdRecorridoAndIdEstudianteOrderByFechaHoraDesc(idRecorrido, idEstudiante))
                .thenReturn(Optional.empty());
        when(eventoRepository.save(any(EventoAbordaje.class))).thenAnswer(invocation -> {
            EventoAbordaje evento = invocation.getArgument(0);
            if (evento.getIdEvento() == null) {
                evento.setIdEvento(UUID.randomUUID());
            }
            if (evento.getCodigoEvento() == null) {
                evento.setCodigoEvento("EAB-0001");
            }
            if (evento.getFechaHora() == null) {
                evento.setFechaHora(OffsetDateTime.now());
            }
            return evento;
        });
        when(eventoRepository.count()).thenReturn(0L);

        EventoAbordajeRequest request = new EventoAbordajeRequest(idRecorrido, idEstudiante, null, "SUBIDA", "Subio al bus");
        EventoAbordajeResponse response = service.registrar(request, new SeguimientoJwtPrincipal(UUID.randomUUID(), "conductor", List.of("ROLE_CONDUCTOR")));

        assertEquals("SUBIDA", response.tipoEvento());
        assertEquals("EAB-0001", response.codigoEvento());
        verify(eventPublisher, times(1)).publishEvent(any(Object.class));
    }

    @Test
    void rechazaBajadaSinSubida() {
        UUID idRecorrido = UUID.randomUUID();
        UUID idEstudiante = UUID.randomUUID();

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
        when(usuariosServiceClient.obtenerEstudiante(idEstudiante)).thenReturn(new EstudianteSnapshot(
                idEstudiante,
                null,
                UUID.randomUUID(),
                "EST-001",
                "Ana",
                "Lopez",
                "Garcia",
                "12345678",
                LocalDate.of(2015, 1, 1),
                "F",
                "5",
                "A",
                "Direccion",
                "ACTIVO",
                "Colegio Uno",
                null
        ));
        when(transporteServiceClient.listarEstudiantesPorRuta(recorrido.getIdRuta())).thenReturn(List.of(
                new RutaEstudianteSnapshot(
                        UUID.randomUUID(),
                        recorrido.getIdRuta(),
                        "Ruta Norte",
                        idEstudiante,
                        "Ana Lopez Garcia",
                        null,
                        null,
                        null,
                        null,
                        LocalDate.now(),
                        null,
                        "ACTIVO"
                )
        ));
        when(eventoRepository.findTopByIdRecorridoAndIdEstudianteOrderByFechaHoraDesc(idRecorrido, idEstudiante))
                .thenReturn(Optional.empty());

        EventoAbordajeRequest request = new EventoAbordajeRequest(idRecorrido, idEstudiante, null, "BAJADA", null);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.registrar(request, new SeguimientoJwtPrincipal(UUID.randomUUID(), "conductor", List.of("ROLE_CONDUCTOR"))));

        assertEquals("No se puede registrar BAJADA sin una SUBIDA previa", ex.getMessage());
        verify(eventPublisher, never()).publishEvent(any(Object.class));
    }

    @Test
    void rechazaSubidaDuplicada() {
        UUID idRecorrido = UUID.randomUUID();
        UUID idEstudiante = UUID.randomUUID();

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

        EventoAbordaje ultimoEvento = EventoAbordaje.builder()
                .idEvento(UUID.randomUUID())
                .idRecorrido(idRecorrido)
                .idEstudiante(idEstudiante)
                .tipoEvento("SUBIDA")
                .fechaHora(OffsetDateTime.now())
                .estado(true)
                .build();

        when(recorridoRepository.findByIdRecorridoAndFechaEliminacionIsNull(idRecorrido)).thenReturn(Optional.of(recorrido));
        when(usuariosServiceClient.obtenerEstudiante(idEstudiante)).thenReturn(new EstudianteSnapshot(
                idEstudiante,
                null,
                UUID.randomUUID(),
                "EST-001",
                "Ana",
                "Lopez",
                "Garcia",
                "12345678",
                LocalDate.of(2015, 1, 1),
                "F",
                "5",
                "A",
                "Direccion",
                "ACTIVO",
                "Colegio Uno",
                null
        ));
        when(transporteServiceClient.listarEstudiantesPorRuta(recorrido.getIdRuta())).thenReturn(List.of(
                new RutaEstudianteSnapshot(
                        UUID.randomUUID(),
                        recorrido.getIdRuta(),
                        "Ruta Norte",
                        idEstudiante,
                        "Ana Lopez Garcia",
                        null,
                        null,
                        null,
                        null,
                        LocalDate.now(),
                        null,
                        "ACTIVO"
                )
        ));
        when(eventoRepository.findTopByIdRecorridoAndIdEstudianteOrderByFechaHoraDesc(idRecorrido, idEstudiante))
                .thenReturn(Optional.of(ultimoEvento));

        EventoAbordajeRequest request = new EventoAbordajeRequest(idRecorrido, idEstudiante, null, "SUBIDA", null);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.registrar(request, new SeguimientoJwtPrincipal(UUID.randomUUID(), "conductor", List.of("ROLE_CONDUCTOR"))));

        assertEquals("No se puede registrar dos eventos consecutivos iguales", ex.getMessage());
        verify(eventPublisher, never()).publishEvent(any(Object.class));
    }
}
