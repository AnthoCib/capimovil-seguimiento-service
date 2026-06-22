package com.capimovil.app.recorrido.dto;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record RecorridoResponse(
        UUID idRecorrido,
        String codigoRecorrido,
        UUID idRuta,
        String nombreRuta,
        List<ColegioRutaResponse> colegios,
        UUID idBus,
        String placaBus,
        UUID idConductor,
        String nombreConductor,
        LocalDate fecha,
        LocalTime horaInicioProgramada,
        LocalTime horaFinProgramada,
        OffsetDateTime horaInicioReal,
        OffsetDateTime horaFinReal,
        String estadoRecorrido,
        String observaciones,
        Boolean estado
) {
}
