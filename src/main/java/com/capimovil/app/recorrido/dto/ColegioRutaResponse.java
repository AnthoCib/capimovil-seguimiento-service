package com.capimovil.app.recorrido.dto;

import java.util.UUID;

public record ColegioRutaResponse(
        UUID idColegio,
        String codigoColegio,
        String nombre
) {
}
