package com.capimovil.app.integration.notificaciones.dto;

public record NotificacionRequest(
        String eventId,
        String idUsuario,
        String idEstudiante,
        String idRecorrido,
        String codigoNotificacion,
        String titulo,
        String mensaje,
        String tipoNotificacion,
        String canal
) {
}
