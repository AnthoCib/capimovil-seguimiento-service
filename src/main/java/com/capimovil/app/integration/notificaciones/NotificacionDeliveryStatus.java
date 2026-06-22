package com.capimovil.app.integration.notificaciones;

public enum NotificacionDeliveryStatus {
    SENT,
    DUPLICATE,
    INVALID_REQUEST,
    TIMEOUT,
    UNAVAILABLE,
    CLIENT_ERROR,
    SERVER_ERROR,
    ERROR
}
