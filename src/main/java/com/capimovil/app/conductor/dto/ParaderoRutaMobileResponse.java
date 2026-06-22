package com.capimovil.app.conductor.dto;

import java.time.LocalTime;
import java.util.UUID;

public record ParaderoRutaMobileResponse(
        UUID idParadero,
        String codigoParadero,
        String nombre,
        String direccion,
        Integer ordenParada,
        LocalTime horaEstimada,
        Double latitud,
        Double longitud
) {
}
