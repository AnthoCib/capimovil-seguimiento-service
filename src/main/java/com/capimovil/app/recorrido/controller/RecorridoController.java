package com.capimovil.app.recorrido.controller;

import com.capimovil.app.recorrido.dto.RecorridoRequest;
import com.capimovil.app.recorrido.dto.RecorridoResponse;
import com.capimovil.app.recorrido.service.RecorridoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/recorridos")
@RequiredArgsConstructor
public class RecorridoController {

    private final RecorridoService recorridoService;

    @GetMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public List<RecorridoResponse> listar() {
        return recorridoService.listar();
    }

    @GetMapping("/{idRecorrido}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public RecorridoResponse buscarPorId(@PathVariable UUID idRecorrido) {
        return recorridoService.buscarPorId(idRecorrido);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public RecorridoResponse registrar(@Valid @RequestBody RecorridoRequest request) {
        return recorridoService.registrar(request);
    }

    @PutMapping("/{idRecorrido}/iniciar")
    @PreAuthorize("hasRole('CONDUCTOR') or hasRole('ADMINISTRADOR')")
    public RecorridoResponse iniciar(@PathVariable UUID idRecorrido) {
        return recorridoService.iniciar(idRecorrido);
    }

    @PutMapping("/{idRecorrido}/finalizar")
    @PreAuthorize("hasRole('CONDUCTOR') or hasRole('ADMINISTRADOR')")
    public RecorridoResponse finalizar(@PathVariable UUID idRecorrido) {
        return recorridoService.finalizar(idRecorrido);
    }
    
    @PostMapping("/{idRecorrido}/cancelar")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public RecorridoResponse cancelar(@PathVariable UUID idRecorrido) {
        return recorridoService.cancelar(idRecorrido);
    }

    @DeleteMapping("/{idRecorrido}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public void eliminar(@PathVariable UUID idRecorrido) {
        recorridoService.eliminar(idRecorrido);
    }
}
