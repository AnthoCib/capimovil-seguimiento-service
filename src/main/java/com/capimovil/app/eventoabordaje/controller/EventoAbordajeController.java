package com.capimovil.app.eventoabordaje.controller;

import com.capimovil.app.auth.security.SeguimientoJwtPrincipal;
import com.capimovil.app.eventoabordaje.dto.EventoAbordajeRequest;
import com.capimovil.app.eventoabordaje.dto.EventoAbordajeResponse;
import com.capimovil.app.eventoabordaje.service.EventoAbordajeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/eventos-abordaje")
@RequiredArgsConstructor
public class EventoAbordajeController {

    private final EventoAbordajeService eventoService;

    @GetMapping("/recorrido/{idRecorrido}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','CONDUCTOR')")
    public List<EventoAbordajeResponse> listarPorRecorrido(@PathVariable UUID idRecorrido) {
        return eventoService.listarPorRecorrido(idRecorrido);
    }

    @GetMapping("/estudiante/{idEstudiante}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','PADRE','PADRE_FAMILIA')")
    public List<EventoAbordajeResponse> listarPorEstudiante(@PathVariable UUID idEstudiante) {
        return eventoService.listarPorEstudiante(idEstudiante);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','CONDUCTOR')")
    public EventoAbordajeResponse registrar(
            @Valid @RequestBody EventoAbordajeRequest request,
            @AuthenticationPrincipal SeguimientoJwtPrincipal principal
    ) {
        return eventoService.registrar(request, principal);
    }
}
