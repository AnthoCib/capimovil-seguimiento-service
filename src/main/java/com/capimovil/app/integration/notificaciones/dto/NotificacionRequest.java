package com.capimovil.app.integration.notificaciones.dto;

public record NotificacionRequest(

        String eventId,
        String idUsuario,
        String idEstudiante,
        String idRecorrido,

        String nombreEstudiante,
        String nombreRuta,
        String origen,
        String destino,
        String nombreParadero,
        String direccionParadero,

        String codigoNotificacion,
        String titulo,
        String mensaje,
        String tipoNotificacion,
        String canal
) {
}