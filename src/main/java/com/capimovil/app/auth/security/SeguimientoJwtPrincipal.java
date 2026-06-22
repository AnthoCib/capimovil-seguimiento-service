package com.capimovil.app.auth.security;

import java.util.List;
import java.util.UUID;

public record SeguimientoJwtPrincipal(
        UUID usuarioId,
        String username,
        List<String> roles
) {
}
