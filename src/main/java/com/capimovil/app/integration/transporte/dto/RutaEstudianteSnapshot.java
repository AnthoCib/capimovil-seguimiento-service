package com.capimovil.app.integration.transporte.dto;

import java.time.LocalDate;
import java.util.UUID;

public record RutaEstudianteSnapshot(
        UUID idRutaEstudiante,
        UUID idRuta,
        String nombreRuta,
        UUID idEstudiante,
        String nombreEstudiante,
        UUID idParaderoSubida,
        String nombreParaderoSubida,
        UUID idParaderoBajada,
        String nombreParaderoBajada,
        LocalDate fechaInicioVigencia,
        LocalDate fechaFinVigencia,
        String estadoAsignacion
) {
}
