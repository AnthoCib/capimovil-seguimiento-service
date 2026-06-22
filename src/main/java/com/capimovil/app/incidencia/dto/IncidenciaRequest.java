package com.capimovil.app.incidencia.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record IncidenciaRequest(
        @NotNull(message = "El recorrido es obligatorio")
        UUID idRecorrido,

        @NotBlank(message = "El tipo de incidencia es obligatorio")
        String tipoIncidencia,

        @NotBlank(message = "La descripcion es obligatoria")
        String descripcion,

        String prioridad
) {
}
