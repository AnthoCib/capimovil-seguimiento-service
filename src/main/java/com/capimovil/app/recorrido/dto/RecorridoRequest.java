package com.capimovil.app.recorrido.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public record RecorridoRequest(
        @NotNull(message = "La ruta es obligatoria")
        UUID idRuta,

        @NotNull(message = "El bus es obligatorio")
        UUID idBus,

        @NotNull(message = "El conductor es obligatorio")
        UUID idConductor,

        @NotNull(message = "La fecha del recorrido es obligatoria")
        LocalDate fecha,

        LocalTime horaInicioProgramada,

        LocalTime horaFinProgramada,

        String observaciones
) {
}
