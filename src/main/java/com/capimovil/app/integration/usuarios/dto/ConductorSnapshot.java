package com.capimovil.app.integration.usuarios.dto;

import java.util.UUID;

public record ConductorSnapshot(
        UUID idConductor,
        UUID idUsuario,
        String codigoConductor,
        String nombres,
        String apellidoPaterno,
        String apellidoMaterno,
        String dni,
        String licencia,
        String telefono,
        String correo
) {
}
