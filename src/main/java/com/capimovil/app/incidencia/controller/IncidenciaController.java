package com.capimovil.app.incidencia.controller;

import com.capimovil.app.auth.security.SeguimientoJwtPrincipal;
import com.capimovil.app.incidencia.dto.AtenderIncidenciaRequest;
import com.capimovil.app.incidencia.dto.IncidenciaRequest;
import com.capimovil.app.incidencia.dto.IncidenciaResponse;
import com.capimovil.app.incidencia.service.IncidenciaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/incidencias")
@RequiredArgsConstructor
public class IncidenciaController {

    private final IncidenciaService incidenciaService;

    @GetMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public List<IncidenciaResponse> listar() {
        return incidenciaService.listar();
    }

    @GetMapping("/{idIncidencia}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','CONDUCTOR')")
    public IncidenciaResponse buscarPorId(@PathVariable UUID idIncidencia) {
        return incidenciaService.buscarPorId(idIncidencia);
    }

    @GetMapping("/recorrido/{idRecorrido}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','CONDUCTOR')")
    public List<IncidenciaResponse> listarPorRecorrido(@PathVariable UUID idRecorrido) {
        return incidenciaService.listarPorRecorrido(idRecorrido);
    }

    @GetMapping("/pendientes")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public List<IncidenciaResponse> listarPendientes() {
        return incidenciaService.listarPendientes();
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','CONDUCTOR')")
    public IncidenciaResponse registrar(
            @Valid @RequestBody IncidenciaRequest request,
            @AuthenticationPrincipal SeguimientoJwtPrincipal principal
    ) {
        return incidenciaService.registrar(request, principal);
    }

    @PutMapping("/{idIncidencia}/atender")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public IncidenciaResponse atender(
            @PathVariable UUID idIncidencia,
            @Valid @RequestBody AtenderIncidenciaRequest request
    ) {
        return incidenciaService.atender(idIncidencia, request);
    }

    @PutMapping("/{idIncidencia}/cerrar")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public IncidenciaResponse cerrar(@PathVariable UUID idIncidencia) {
        return incidenciaService.cerrar(idIncidencia);
    }

    @DeleteMapping("/{idIncidencia}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public void eliminar(@PathVariable UUID idIncidencia) {
        incidenciaService.eliminar(idIncidencia);
    }
}
