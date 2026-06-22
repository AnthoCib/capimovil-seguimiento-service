package com.capimovil.app.eventoabordaje.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record EventoAbordajeResponse(
        UUID idEvento,
        String codigoEvento,
        UUID idRecorrido,
        String codigoRecorrido,
        UUID idEstudiante,
        String nombreEstudiante,
        UUID idParadero,
        String nombreParadero,
        UUID registradoPor,
        String usernameRegistrador,
        String tipoEvento,
        OffsetDateTime fechaHora,
        String observacion
) {
}
