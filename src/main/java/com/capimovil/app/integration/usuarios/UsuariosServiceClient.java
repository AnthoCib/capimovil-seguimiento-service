package com.capimovil.app.integration.usuarios;

import com.capimovil.app.auth.security.JwtService;
import com.capimovil.app.integration.usuarios.dto.ConductorSnapshot;
import com.capimovil.app.integration.usuarios.dto.EstudianteSnapshot;
import com.capimovil.app.integration.usuarios.dto.PadreSnapshot;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;
import java.util.UUID;

@Component
public class UsuariosServiceClient {

    private static final String CORRELATION_ID_HEADER = "X-Correlation-Id";

    private final RestClient restClient;
    private final JwtService jwtService;

    public UsuariosServiceClient(
            RestClient.Builder restClientBuilder,
            JwtService jwtService,
            @Value("${app.integrations.usuarios-service.base-url}") String baseUrl
    ) {
        this.restClient = restClientBuilder
                .baseUrl(baseUrl)
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .build();
        this.jwtService = jwtService;
    }

    public EstudianteSnapshot obtenerEstudiante(UUID idEstudiante) {
        try {
            EstudianteSnapshot estudiante = restClient.get()
                    .uri("/api/estudiantes/{id}", idEstudiante)
                    .headers(this::aplicarSeguridadInterna)
                    .retrieve()
                    .body(EstudianteSnapshot.class);

            if (estudiante == null) {
                throw new IntegracionUsuariosException(
                        "Usuarios-service devolvió una respuesta vacía para el estudiante " + idEstudiante
                );
            }

            return estudiante;

        } catch (RestClientResponseException ex) {
            throw traducirExcepcionIntegracion("Estudiante", idEstudiante, ex);
        }
    }

    public List<ConductorSnapshot> listarConductores() {
        try {
            List<ConductorSnapshot> conductores = restClient.get()
                    .uri("/api/conductores")
                    .headers(this::aplicarSeguridadInterna)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<ConductorSnapshot>>() {});

            return conductores != null ? conductores : List.of();

        } catch (RestClientResponseException ex) {
            throw new IntegracionUsuariosException(
                    "No fue posible obtener la lista de conductores. HTTP "
                            + ex.getStatusCode().value()
                            + ". Respuesta: "
                            + ex.getResponseBodyAsString(),
                    ex
            );
        }
    }

    public ConductorSnapshot obtenerConductor(UUID idConductor) {
        try {
            ConductorSnapshot conductor = restClient.get()
                    .uri("/api/conductores/{id}", idConductor)
                    .headers(this::aplicarSeguridadInterna)
                    .retrieve()
                    .body(ConductorSnapshot.class);

            if (conductor == null) {
                throw new IntegracionUsuariosException(
                        "Usuarios-service devolvió una respuesta vacía para el conductor " + idConductor
                );
            }

            return conductor;

        } catch (RestClientResponseException ex) {
            throw traducirExcepcionIntegracion("Conductor", idConductor, ex);
        }
    }

    public ConductorSnapshot obtenerConductorPorUsuario(UUID idUsuario) {
        try {
            ConductorSnapshot conductor = restClient.get()
                    .uri("/api/conductores/usuario/{idUsuario}", idUsuario)
                    .headers(this::aplicarSeguridadInterna)
                    .retrieve()
                    .body(ConductorSnapshot.class);

            if (conductor == null) {
                throw new IntegracionUsuariosException(
                        "Usuarios-service devolvió una respuesta vacía para el usuario " + idUsuario
                );
            }

            return conductor;

        } catch (RestClientResponseException ex) {
            throw traducirExcepcionIntegracion("Conductor asociado al usuario", idUsuario, ex);
        }
    }

    public PadreSnapshot obtenerPadre(UUID idPadre) {
        try {
            PadreSnapshot padre = restClient.get()
                    .uri("/api/padres/{id}", idPadre)
                    .headers(this::aplicarSeguridadInterna)
                    .retrieve()
                    .body(PadreSnapshot.class);

            if (padre == null) {
                throw new IntegracionUsuariosException(
                        "Usuarios-service devolvió una respuesta vacía para el padre " + idPadre
                );
            }

            return padre;

        } catch (RestClientResponseException ex) {
            throw traducirExcepcionIntegracion("Padre", idPadre, ex);
        }
    }

    private void aplicarSeguridadInterna(HttpHeaders headers) {
        headers.setBearerAuth(
                jwtService.generarTokenInterno(
                        "capimovil-seguimiento-service",
                        "ADMINISTRADOR"
                )
        );

        String correlationId = obtenerHeader(CORRELATION_ID_HEADER);

        if (correlationId != null && !correlationId.isBlank()) {
            headers.set(CORRELATION_ID_HEADER, correlationId);
        }
    }

    private String obtenerHeader(String nombre) {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();

        if (!(attributes instanceof ServletRequestAttributes servletAttributes)) {
            return null;
        }

        return servletAttributes.getRequest().getHeader(nombre);
    }

    private RuntimeException traducirExcepcionIntegracion(
            String recurso,
            UUID id,
            RestClientResponseException ex
    ) {
        int status = ex.getStatusCode().value();

        if (status == 401 || status == 403) {
            return new IntegracionUsuariosException(
                    "Usuarios-service rechazó la autorización al consultar "
                            + recurso.toLowerCase()
                            + ". HTTP "
                            + status
                            + ". Respuesta: "
                            + ex.getResponseBodyAsString(),
                    ex
            );
        }

        if (status == 404) {
            return new IllegalArgumentException(recurso + " no encontrado: " + id, ex);
        }

        return new IntegracionUsuariosException(
                "No fue posible consultar "
                        + recurso.toLowerCase()
                        + ". HTTP "
                        + status
                        + ". Respuesta: "
                        + ex.getResponseBodyAsString(),
                ex
        );
    }
}