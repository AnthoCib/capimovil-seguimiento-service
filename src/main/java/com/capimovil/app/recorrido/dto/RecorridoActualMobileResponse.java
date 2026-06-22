package com.capimovil.app.recorrido.dto;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.UUID;

public record RecorridoActualMobileResponse(
        UUID idRecorrido,
        String codigoRecorrido,
        UUID idRuta,
        String nombreRuta,
        UUID idBus,
        String placaBus,
        UUID idConductor,
        String nombreConductor,
        LocalDate fecha,
        LocalTime horaInicioProgramada,
        LocalTime horaFinProgramada,
        OffsetDateTime horaInicioReal,
        OffsetDateTime horaFinReal,
        String estadoRecorrido
) {
}
