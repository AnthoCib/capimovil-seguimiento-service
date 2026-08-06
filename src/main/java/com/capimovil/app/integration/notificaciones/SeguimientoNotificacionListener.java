package com.capimovil.app.integration.notificaciones;

import com.capimovil.app.integration.notificaciones.dto.NotificacionRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
@Slf4j
public class SeguimientoNotificacionListener {

    private final NotificacionesServiceClient notificacionesServiceClient;

    @TransactionalEventListener(
            phase = TransactionPhase.AFTER_COMMIT
    )
    public void onNotificacion(
            SeguimientoNotificacionEvent event
    ) {
        NotificacionRequest request =
                new NotificacionRequest(
                        event.eventId(),
                        event.idUsuario(),
                        event.idEstudiante(),
                        event.idRecorrido(),

                        event.nombreEstudiante(),
                        event.nombreRuta(),
                        event.origen(),
                        event.destino(),
                        event.nombreParadero(),
                        event.direccionParadero(),

                        event.codigoNotificacion(),
                        event.titulo(),
                        event.mensaje(),
                        event.tipoNotificacion(),
                        event.canal()
                );

        NotificacionDeliveryStatus status =
                notificacionesServiceClient.enviar(request);

        if (
                status != NotificacionDeliveryStatus.SENT
                        && status
                        != NotificacionDeliveryStatus.DUPLICATE
        ) {
            log.warn(
                    "Falló el envío de la notificación. eventId={} status={}",
                    event.eventId(),
                    status
            );
        }
    }
}