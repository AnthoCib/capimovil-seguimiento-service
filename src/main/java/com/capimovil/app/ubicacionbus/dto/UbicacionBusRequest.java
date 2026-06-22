package com.capimovil.app.ubicacionbus.dto;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public record UbicacionBusRequest(
        @NotNull(message = "El recorrido es obligatorio")
        UUID idRecorrido,

        @NotNull(message = "La latitud es obligatoria")
        BigDecimal latitud,

        @NotNull(message = "La longitud es obligatoria")
        BigDecimal longitud,

        BigDecimal velocidad,

        BigDecimal precisionMetros,

        String fuente
) {
}
