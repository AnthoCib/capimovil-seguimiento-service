package com.capimovil.app.integration.notificaciones;

import com.capimovil.app.auth.security.JwtService;
import com.capimovil.app.integration.notificaciones.dto.NotificacionRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.net.SocketTimeoutException;
import java.util.concurrent.TimeoutException;

@Component
@Slf4j
public class NotificacionesServiceClient {

    private final RestClient restClient;
    private final JwtService jwtService;
    private final String urlNotificaciones;

    public NotificacionesServiceClient(
            RestClient.Builder restClientBuilder,
            JwtService jwtService,
            @Value("${app.integrations.notificaciones-service.base-url}") String baseUrl
    ) {
        this.restClient = restClientBuilder
                .baseUrl(baseUrl)
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .build();
        this.jwtService = jwtService;
        this.urlNotificaciones = baseUrl;
    }

    public NotificacionDeliveryStatus enviar(NotificacionRequest request) {
        if (request == null || request.eventId() == null || request.idUsuario() == null) {
            return NotificacionDeliveryStatus.INVALID_REQUEST;
        }

        try {
            restClient.post()
                    .uri("/api/mongo/notificaciones")
                    .headers(this::aplicarSeguridadInterna)
                    .body(request)
                    .retrieve()
                    .toBodilessEntity();
            log.info("Notificacion enviada al servicio de notificaciones. eventId={} codigo={} destino={} url={}",
                    request.eventId(), request.codigoNotificacion(), request.idUsuario(), urlNotificaciones);
            return NotificacionDeliveryStatus.SENT;
        } catch (RestClientResponseException ex) {
            if (ex.getStatusCode().value() == 409) {
                return NotificacionDeliveryStatus.DUPLICATE;
            }
            if (ex.getStatusCode().is4xxClientError()) {
                return NotificacionDeliveryStatus.CLIENT_ERROR;
            }
            if (ex.getStatusCode().is5xxServerError()) {
                return NotificacionDeliveryStatus.SERVER_ERROR;
            }
            return NotificacionDeliveryStatus.ERROR;
        } catch (ResourceAccessException ex) {
            if (esTimeout(ex)) {
                return NotificacionDeliveryStatus.TIMEOUT;
            }
            return NotificacionDeliveryStatus.UNAVAILABLE;
        } catch (Exception ex) {
            return NotificacionDeliveryStatus.ERROR;
        }
    }

    private void aplicarSeguridadInterna(HttpHeaders headers) {
        headers.setBearerAuth(jwtService.generarTokenInterno("capimovil-seguimiento-service", "SISTEMA"));
        String correlationId = obtenerHeader("X-Correlation-Id");
        if (correlationId != null && !correlationId.isBlank()) {
            headers.set("X-Correlation-Id", correlationId);
        }
    }

    private boolean esTimeout(Throwable throwable) {
        Throwable actual = throwable;
        while (actual != null) {
            if (actual instanceof SocketTimeoutException || actual instanceof TimeoutException) {
                return true;
            }
            actual = actual.getCause();
        }
        return false;
    }

    private String obtenerHeader(String name) {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        if (!(attributes instanceof ServletRequestAttributes servletRequestAttributes)) {
            return null;
        }
        return servletRequestAttributes.getRequest().getHeader(name);
    }
}
