package com.capimovil.app.integration.transporte.dto;

import java.time.LocalTime;
import java.util.UUID;

public record ParaderoSnapshot(
        UUID idParadero,
        UUID idRuta,
        String nombreRuta,
        String codigoParadero,
        String nombre,
        String direccion,
        Integer orden,
        LocalTime horaEstimada,
        Boolean estado,
        Double latitud,
        Double longitud
) {
}
