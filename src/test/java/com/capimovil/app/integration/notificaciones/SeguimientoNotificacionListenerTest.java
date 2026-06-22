package com.capimovil.app.integration.notificaciones;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SeguimientoNotificacionListenerTest {

    @Test
    void noRevierteFlujoCuandoFallaNotificaciones() {
        NotificacionesServiceClient client = Mockito.mock(NotificacionesServiceClient.class);
        SeguimientoNotificacionListener listener = new SeguimientoNotificacionListener(client);

        SeguimientoNotificacionEvent event = new SeguimientoNotificacionEvent(
                "evento-123",
                UUID.randomUUID().toString(),
                UUID.randomUUID().toString(),
                UUID.randomUUID().toString(),
                "REC-0001",
                "Recorrido iniciado",
                "El recorrido fue iniciado",
                "RECORRIDO_INICIADO",
                "SISTEMA"
        );

        when(client.enviar(Mockito.any())).thenReturn(NotificacionDeliveryStatus.TIMEOUT);

        assertDoesNotThrow(() -> listener.onNotificacion(event));

        verify(client).enviar(Mockito.any());
    }
}
