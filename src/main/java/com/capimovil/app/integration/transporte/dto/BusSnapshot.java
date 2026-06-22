package com.capimovil.app.integration.transporte.dto;

import java.time.LocalDate;
import java.util.UUID;

public record BusSnapshot(
        UUID idBus,
        String codigoBus,
        String placa,
        String marca,
        String modelo,
        String color,
        Integer anio,
        Integer capacidad,
        String estadoOperacion,
        Boolean seguroVigente,
        LocalDate fechaVencimientoSoat,
        LocalDate fechaRevisionTecnica,
        Boolean estado
) {
}
