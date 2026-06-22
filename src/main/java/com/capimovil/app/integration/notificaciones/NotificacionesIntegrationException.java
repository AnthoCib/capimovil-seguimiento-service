package com.capimovil.app.integration.notificaciones;

public class NotificacionesIntegrationException extends RuntimeException {

    public NotificacionesIntegrationException(String message) {
        super(message);
    }

    public NotificacionesIntegrationException(String message, Throwable cause) {
        super(message, cause);
    }
}
