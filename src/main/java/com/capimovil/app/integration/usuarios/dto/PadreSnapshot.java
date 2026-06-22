package com.capimovil.app.integration.usuarios.dto;

import java.util.UUID;

public record PadreSnapshot(
        UUID idPadre,
        UUID idUsuario,
        String codigoPadre,
        String nombres,
        String apellidoPaterno,
        String apellidoMaterno,
        String dni,
        String telefono,
        String correo
) {
}
