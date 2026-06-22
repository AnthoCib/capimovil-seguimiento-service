package com.capimovil.app.incidencia.dto;

import jakarta.validation.constraints.NotBlank;

public record AtenderIncidenciaRequest(
        @NotBlank(message = "La solucion es obligatoria")
        String solucion
) {
}
