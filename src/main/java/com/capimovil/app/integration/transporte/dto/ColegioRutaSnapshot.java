package com.capimovil.app.integration.transporte.dto;

import java.util.UUID;

public record ColegioRutaSnapshot(
        UUID idColegio,
        String codigoColegio,
        String nombre
) {
}
