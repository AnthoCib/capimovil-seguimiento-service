package com.capimovil.app.shared.exception;

import com.capimovil.app.integration.notificaciones.NotificacionesIntegrationException;
import com.capimovil.app.integration.transporte.IntegracionTransporteException;
import com.capimovil.app.integration.usuarios.IntegracionUsuariosException;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;
import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiErrorResponse handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            errors.put(fieldError.getField(), fieldError.getDefaultMessage());
        }
        return error(HttpStatus.BAD_REQUEST, "La solicitud contiene campos invalidos", errors);
    }

    @ExceptionHandler({
            IllegalArgumentException.class,
            IllegalStateException.class,
            ConstraintViolationException.class,
            HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class
    })
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiErrorResponse handleBadRequest(Exception ex) {
        return error(HttpStatus.BAD_REQUEST, resolverMensaje(ex), null);
    }

    @ExceptionHandler({
            AuthenticationException.class,
            AuthenticationCredentialsNotFoundException.class
    })
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ApiErrorResponse handleAuth(AuthenticationException ex) {
        return error(HttpStatus.UNAUTHORIZED, "Credenciales invalidas o sesion expirada", null);
    }

    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ApiErrorResponse handleAccessDenied(AccessDeniedException ex) {
        return error(HttpStatus.FORBIDDEN, "No tiene permisos para realizar esta operacion", null);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ApiErrorResponse handleDataIntegrity(DataIntegrityViolationException ex) {
        return error(HttpStatus.CONFLICT, "La operacion viola una restriccion de datos", null);
    }

    @ExceptionHandler({
            RestClientResponseException.class,
            RestClientException.class,
            ResourceAccessException.class,
            IntegracionUsuariosException.class,
            IntegracionTransporteException.class,
            NotificacionesIntegrationException.class
    })
    @ResponseStatus(HttpStatus.BAD_GATEWAY)
    public ApiErrorResponse handleIntegration(Exception ex) {
        return error(HttpStatus.BAD_GATEWAY, ex.getMessage() == null ? "No fue posible consultar un servicio de integracion" : ex.getMessage(), null);
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiErrorResponse> handleResponseStatusException(ResponseStatusException ex) {
        HttpStatus status = HttpStatus.valueOf(ex.getStatusCode().value());

        return ResponseEntity
                .status(status)
                .body(error(
                        status,
                        ex.getReason() == null ? status.getReasonPhrase() : ex.getReason(),
                        null
                ));
    }
    
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ApiErrorResponse handleUnexpected(Exception ex) {
        log.error("Unhandled exception", ex);
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno del servidor", null);
    }

    private ApiErrorResponse error(HttpStatus status, String message, Map<String, String> validationErrors) {
        return new ApiErrorResponse(
                OffsetDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                message,
                validationErrors
        );
    }

    private String resolverMensaje(Exception ex) {
        if (ex instanceof MethodArgumentTypeMismatchException mismatch
                && mismatch.getRequiredType() != null
                && "UUID".equals(mismatch.getRequiredType().getSimpleName())) {
            return "El identificador enviado no tiene formato UUID valido";
        }

        String message = ex.getMessage();
        return message == null || message.isBlank() ? "Solicitud invalida" : message;
    }
}
