package com.capimovil.app.security;

import com.capimovil.app.eventoabordaje.controller.EventoAbordajeController;
import com.capimovil.app.ubicacionbus.controller.UbicacionBusController;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.prepost.PreAuthorize;

import java.lang.reflect.Method;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertTrue;

class SeguimientoRolesContractTest {

    @Test
    void eventosDeAbordajeAceptanPadreFamilia() throws Exception {
        Method method = EventoAbordajeController.class.getMethod("listarPorEstudiante", UUID.class);
        PreAuthorize preAuthorize = method.getAnnotation(PreAuthorize.class);

        assertTrue(preAuthorize.value().contains("PADRE_FAMILIA"));
    }

    @Test
    void ubicacionUltimaAceptaPadreFamilia() throws Exception {
        Method method = UbicacionBusController.class.getMethod("obtenerUltimaPorRecorrido", UUID.class);
        PreAuthorize preAuthorize = method.getAnnotation(PreAuthorize.class);

        assertTrue(preAuthorize.value().contains("PADRE_FAMILIA"));
    }
}
