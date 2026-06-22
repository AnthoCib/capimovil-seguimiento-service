package com.capimovil.app.integration.transporte.dto;

import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

public record RutaSnapshot(
        UUID idRuta,
        String codigoRuta,
        String nombre,
        String descripcion,
        String turno,
        LocalTime horaInicio,
        LocalTime horaFin,
        String puntoInicio,
        String puntoFin,
        String estadoRuta,
        Boolean estado,
        List<ColegioRutaSnapshot> colegios
) {
}
