package com.capimovil.app.incidencia.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record IncidenciaResponse(
        UUID idIncidencia,
        String codigoIncidencia,
        UUID idRecorrido,
        String codigoRecorrido,
        UUID idConductor,
        String nombreConductor,
        UUID reportadoPor,
        String usernameReportador,
        String tipoIncidencia,
        String descripcion,
        String prioridad,
        String estadoIncidencia,
        OffsetDateTime fechaHora,
        OffsetDateTime fechaCierre,
        String solucion,
        Boolean estado
) {
}
