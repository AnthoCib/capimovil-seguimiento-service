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

    public ConductorSnapshot obtenerConductor(UUID idConductor) {
        List<ConductorSnapshot> conductores = listarConductores();
        return conductores.stream()
                .filter(conductor -> idConductor.equals(conductor.idConductor()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Conductor no encontrado"));
    }

    public EstudianteSnapshot obtenerEstudiante(UUID idEstudiante) {
        try {
            return restClient.get()
                    .uri("/api/estudiantes/{idEstudiante}", idEstudiante)
                    .headers(this::aplicarSeguridadInterna)
                    .retrieve()
                    .body(EstudianteSnapshot.class);
        } catch (RestClientResponseException ex) {
            if (ex.getStatusCode().value() == 404) {
                throw new IllegalArgumentException("Estudiante no encontrado");
            }
            throw new IntegracionUsuariosException("No fue posible consultar el estudiante", ex);
        }
    }

    public PadreSnapshot obtenerPadre(UUID idPadre) {
        List<PadreSnapshot> padres = listarPadres();
        return padres.stream()
                .filter(padre -> idPadre.equals(padre.idPadre()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Padre no encontrado"));
    }

    public List<ConductorSnapshot> listarConductores() {
        try {
            return restClient.get()
                    .uri("/api/conductores")
                    .headers(this::aplicarSeguridadInterna)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<ConductorSnapshot>>() {});
        } catch (RestClientResponseException ex) {
            throw new IntegracionUsuariosException("No fue posible obtener conductores", ex);
        }
    }

    public List<PadreSnapshot> listarPadres() {
        try {
            return restClient.get()
                    .uri("/api/padres")
                    .headers(this::aplicarSeguridadInterna)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<PadreSnapshot>>() {});
        } catch (RestClientResponseException ex) {
            throw new IntegracionUsuariosException("No fue posible obtener padres", ex);
        }
    }

    private void aplicarSeguridadInterna(HttpHeaders headers) {
        headers.setBearerAuth(jwtService.generarTokenInterno("capimovil-seguimiento-service", "ADMINISTRADOR"));
        String correlationId = obtenerHeader("X-Correlation-Id");
        if (correlationId != null && !correlationId.isBlank()) {
            headers.set("X-Correlation-Id", correlationId);
        }
    }

    private String obtenerHeader(String name) {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        if (!(attributes instanceof ServletRequestAttributes servletRequestAttributes)) {
            return null;
        }
        return servletRequestAttributes.getRequest().getHeader(name);
    }
}
