package com.capimovil.app.integration.transporte;

import com.capimovil.app.auth.security.JwtService;
import com.capimovil.app.integration.transporte.dto.BusSnapshot;
import com.capimovil.app.integration.transporte.dto.ParaderoSnapshot;
import com.capimovil.app.integration.transporte.dto.RutaEstudianteSnapshot;
import com.capimovil.app.integration.transporte.dto.RutaSnapshot;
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
public class TransporteServiceClient {

    private final RestClient restClient;
    private final JwtService jwtService;

    public TransporteServiceClient(
            RestClient.Builder restClientBuilder,
            JwtService jwtService,
            @Value("${app.integrations.transporte-service.base-url}") String baseUrl
    ) {
        this.restClient = restClientBuilder
                .baseUrl(baseUrl)
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .build();
        this.jwtService = jwtService;
    }

    public RutaSnapshot obtenerRuta(UUID idRuta) {
        try {
            return restClient.get()
                    .uri("/api/rutas/{idRuta}", idRuta)
                    .headers(this::aplicarSeguridadInterna)
                    .retrieve()
                    .body(RutaSnapshot.class);
        } catch (RestClientResponseException ex) {
            if (ex.getStatusCode().value() == 404) {
                throw new IllegalArgumentException("Ruta no encontrada");
            }
            throw new IntegracionTransporteException("No fue posible consultar la ruta", ex);
        }
    }

    public BusSnapshot obtenerBus(UUID idBus) {
        try {
            return restClient.get()
                    .uri("/api/buses/{idBus}", idBus)
                    .headers(this::aplicarSeguridadInterna)
                    .retrieve()
                    .body(BusSnapshot.class);
        } catch (RestClientResponseException ex) {
            if (ex.getStatusCode().value() == 404) {
                throw new IllegalArgumentException("Bus no encontrado");
            }
            throw new IntegracionTransporteException("No fue posible consultar el bus", ex);
        }
    }

    public List<RutaEstudianteSnapshot> listarEstudiantesPorRuta(UUID idRuta) {
        try {
            System.out.println("=== INTEGRACION TRANSPORTE ===");
            System.out.println("Consultando estudiantes de ruta: " + idRuta);

            List<RutaEstudianteSnapshot> resultado = restClient.get()
                    .uri("/api/rutas-estudiantes/ruta/{idRuta}", idRuta)
                    .headers(this::aplicarSeguridadInterna)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<RutaEstudianteSnapshot>>() {});

            System.out.println("Cantidad estudiantes recibidos: " + (resultado == null ? 0 : resultado.size()));

            return resultado == null ? List.of() : resultado;

        } catch (RestClientResponseException ex) {
            System.out.println("ERROR transporte status: " + ex.getStatusCode().value());
            System.out.println("ERROR transporte body: " + ex.getResponseBodyAsString());

            throw new IntegracionTransporteException(
                    "No fue posible consultar los estudiantes de la ruta. Status: "
                            + ex.getStatusCode().value()
                            + " Body: "
                            + ex.getResponseBodyAsString(),
                    ex
            );
        }
    }
    public List<ParaderoSnapshot> listarParaderosPorRuta(UUID idRuta) {
        try {
            System.out.println("Consultando paraderos de ruta: " + idRuta);

            List<ParaderoSnapshot> resultado = restClient.get()
                    .uri("/api/paraderos/ruta/{idRuta}", idRuta)
                    .headers(this::aplicarSeguridadInterna)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<ParaderoSnapshot>>() {});

            System.out.println("Cantidad paraderos recibidos: " + (resultado == null ? 0 : resultado.size()));

            return resultado == null ? List.of() : resultado;

        } catch (RestClientResponseException ex) {
            System.out.println("ERROR paraderos transporte status: " + ex.getStatusCode().value());
            System.out.println("ERROR paraderos transporte body: " + ex.getResponseBodyAsString());

            throw new IntegracionTransporteException(
                    "No fue posible consultar los paraderos de la ruta. Status: "
                            + ex.getStatusCode().value()
                            + " Body: "
                            + ex.getResponseBodyAsString(),
                    ex
            );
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
