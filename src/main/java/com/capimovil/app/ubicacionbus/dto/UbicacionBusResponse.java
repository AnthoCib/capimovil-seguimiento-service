package com.capimovil.app.ubicacionbus.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record UbicacionBusResponse(
        UUID idUbicacion,
        String codigoUbicacion,
        UUID idRecorrido,
        BigDecimal latitud,
        BigDecimal longitud,
        BigDecimal velocidad,
        BigDecimal precisionMetros,
        String fuente,
        OffsetDateTime fechaHora
) {
}
