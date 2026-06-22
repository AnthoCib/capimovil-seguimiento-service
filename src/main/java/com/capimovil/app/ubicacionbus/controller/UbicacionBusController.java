package com.capimovil.app.ubicacionbus.controller;

import com.capimovil.app.ubicacionbus.dto.UbicacionBusRequest;
import com.capimovil.app.ubicacionbus.dto.UbicacionBusResponse;
import com.capimovil.app.ubicacionbus.service.UbicacionBusService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/ubicaciones-bus")
@RequiredArgsConstructor
public class UbicacionBusController {

    private final UbicacionBusService ubicacionBusService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','CONDUCTOR')")
    public UbicacionBusResponse registrar(@Valid @RequestBody UbicacionBusRequest request) {
        return ubicacionBusService.registrar(request);
    }

    @GetMapping("/recorrido/{idRecorrido}/ultima")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','CONDUCTOR','PADRE','PADRE_FAMILIA')")
    public UbicacionBusResponse obtenerUltimaPorRecorrido(@PathVariable UUID idRecorrido) {
        return ubicacionBusService.obtenerUltimaPorRecorrido(idRecorrido);
    }

    @GetMapping("/recorrido/{idRecorrido}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','CONDUCTOR')")
    public List<UbicacionBusResponse> listarPorRecorrido(@PathVariable UUID idRecorrido) {
        return ubicacionBusService.listarPorRecorrido(idRecorrido);
    }
}
