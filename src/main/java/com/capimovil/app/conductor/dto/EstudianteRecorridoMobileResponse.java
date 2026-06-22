package com.capimovil.app.conductor.dto;

import java.util.UUID;

public record EstudianteRecorridoMobileResponse(
        UUID idEstudiante,
        String codigoEstudiante,
        String nombreCompleto,
        UUID idColegio,
        String nombreColegio,
        UUID idParaderoSubida,
        String nombreParaderoSubida,
        UUID idParaderoBajada,
        String nombreParaderoBajada,
        String estadoEvento
) {
}
