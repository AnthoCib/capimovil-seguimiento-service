package com.capimovil.app.integration.notificaciones;

public record SeguimientoNotificacionEvent(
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
