package com.capimovil.app.eventoabordaje.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record EventoAbordajeRequest(
        @NotNull(message = "El recorrido es obligatorio")
        UUID idRecorrido,

        @NotNull(message = "El estudiante es obligatorio")
        UUID idEstudiante,

        UUID idParadero,

        @NotBlank(message = "El tipo de evento es obligatorio")
        String tipoEvento,

        String observacion
) {
}
