package com.capimovil.app.conductor.controller;

import com.capimovil.app.auth.security.SeguimientoJwtPrincipal;
import com.capimovil.app.conductor.dto.EstudianteRecorridoMobileResponse;
import com.capimovil.app.conductor.dto.ParaderoRutaMobileResponse;
import com.capimovil.app.conductor.dto.UbicacionBusMobileRequest;
import com.capimovil.app.recorrido.dto.RecorridoActualMobileResponse;
import com.capimovil.app.recorrido.service.RecorridoService;
import com.capimovil.app.ubicacionbus.dto.UbicacionBusRequest;
import com.capimovil.app.ubicacionbus.dto.UbicacionBusResponse;
import com.capimovil.app.ubicacionbus.service.UbicacionBusService;
import com.capimovil.app.eventoabordaje.repository.EventoAbordajeRepository;
import com.capimovil.app.integration.transporte.TransporteServiceClient;
import com.capimovil.app.integration.transporte.dto.RutaEstudianteSnapshot;
import com.capimovil.app.integration.usuarios.UsuariosServiceClient;
import com.capimovil.app.integration.usuarios.dto.EstudianteSnapshot;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/mobile/conductor")
@RequiredArgsConstructor
public class ConductorMobileController {

    private final RecorridoService recorridoService;
    private final TransporteServiceClient transporteServiceClient;
    private final UsuariosServiceClient usuariosServiceClient;
    private final UbicacionBusService ubicacionBusService;
    private final EventoAbordajeRepository eventoAbordajeRepository;

    @GetMapping("/debug-auth")
    @PreAuthorize("isAuthenticated()")
    public Map<String, Object> debugAuth(
            Authentication authentication,
            @AuthenticationPrincipal SeguimientoJwtPrincipal principal
    ) {
        return Map.of(
                "username", principal.username(),
                "idUsuario", principal.usuarioId(),
                "authorities", authentication.getAuthorities().stream()
                        .map(authority -> authority.getAuthority())
                        .toList()
        );
    }

    @GetMapping("/recorrido-actual")
    @PreAuthorize("hasRole('CONDUCTOR')")
    public RecorridoActualMobileResponse obtenerRecorridoActual(
            @AuthenticationPrincipal SeguimientoJwtPrincipal principal
    ) {
        return recorridoService.obtenerRecorridoActualPorUsuarioConductor(principal.usuarioId());
    }

    @GetMapping("/estudiantes-recorrido")
    @PreAuthorize("hasRole('CONDUCTOR')")
    public List<EstudianteRecorridoMobileResponse> listarEstudiantesRecorridoActual(
            @AuthenticationPrincipal SeguimientoJwtPrincipal principal
    ) {
        RecorridoActualMobileResponse recorrido = recorridoService.obtenerRecorridoActualPorUsuarioConductor(principal.usuarioId());
        List<RutaEstudianteSnapshot> estudiantes = transporteServiceClient.listarEstudiantesPorRuta(recorrido.idRuta());

        return estudiantes.stream()
                .map(estudiante -> {
                    EstudianteSnapshot snapshot = estudiantesSnapshot(estudiante.idEstudiante());
                    return new EstudianteRecorridoMobileResponse(
                            estudiante.idEstudiante(),
                            snapshot.codigoEstudiante(),
                            estudiante.nombreEstudiante(),
                            snapshot.idColegio(),
                            snapshot.nombreColegio(),
                            estudiante.idParaderoSubida(),
                            estudiante.nombreParaderoSubida(),
                            estudiante.idParaderoBajada(),
                            estudiante.nombreParaderoBajada(),
                            obtenerEstadoEvento(recorrido.idRecorrido(), estudiante.idEstudiante())
                    );
                })
                .toList();
    }

    @GetMapping("/paraderos-ruta")
    @PreAuthorize("hasRole('CONDUCTOR')")
    public List<ParaderoRutaMobileResponse> listarParaderosRutaActual(
            @AuthenticationPrincipal SeguimientoJwtPrincipal principal
    ) {
        RecorridoActualMobileResponse recorrido = recorridoService.obtenerRecorridoActualPorUsuarioConductor(principal.usuarioId());
        return transporteServiceClient.listarParaderosPorRuta(recorrido.idRuta())
                .stream()
                .map(paradero -> new ParaderoRutaMobileResponse(
                        paradero.idParadero(),
                        paradero.codigoParadero(),
                        paradero.nombre(),
                        paradero.direccion(),
                        paradero.orden(),
                        paradero.horaEstimada(),
                        null,
                        null
                ))
                .toList();
    }

    @PostMapping("/ubicacion")
    @PreAuthorize("hasRole('CONDUCTOR')")
    public UbicacionBusResponse registrarUbicacionBus(
            @Valid @RequestBody UbicacionBusMobileRequest request,
            @AuthenticationPrincipal SeguimientoJwtPrincipal principal
    ) {
        RecorridoActualMobileResponse recorrido = recorridoService.obtenerRecorridoActualPorUsuarioConductor(principal.usuarioId());

        UbicacionBusRequest requestConRecorridoActual = new UbicacionBusRequest(
                recorrido.idRecorrido(),
                request.latitud(),
                request.longitud(),
                request.velocidad(),
                request.precisionMetros(),
                request.fuente()
        );

        return ubicacionBusService.registrar(requestConRecorridoActual);
    }

    @GetMapping("/ubicacion-actual")
    @PreAuthorize("hasRole('CONDUCTOR')")
    public UbicacionBusResponse obtenerUbicacionActualBus(
            @AuthenticationPrincipal SeguimientoJwtPrincipal principal
    ) {
        RecorridoActualMobileResponse recorrido = recorridoService.obtenerRecorridoActualPorUsuarioConductor(principal.usuarioId());
        return ubicacionBusService.obtenerUltimaPorRecorrido(recorrido.idRecorrido());
    }

    private String obtenerEstadoEvento(java.util.UUID idRecorrido, java.util.UUID idEstudiante) {
        return eventoAbordajeRepository.findTopByIdRecorridoAndIdEstudianteOrderByFechaHoraDesc(idRecorrido, idEstudiante)
                .map(evento -> evento.getTipoEvento())
                .orElse("PENDIENTE");
    }

    private EstudianteSnapshot estudiantesSnapshot(java.util.UUID idEstudiante) {
        return usuariosServiceClient.obtenerEstudiante(idEstudiante);
    }
}
