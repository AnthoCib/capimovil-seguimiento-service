package com.capimovil.app.auth.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
public class JwtService {

    @Value("${app.jwt.secret}")
    private String jwtSecret;

    @Value("${app.jwt.expiration-ms}")
    private Long jwtExpirationMs;

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
    }

    public String generarTokenInterno(String subject, String... roles) {
        Date ahora = new Date();
        Date expiracion = new Date(ahora.getTime() + jwtExpirationMs);

        List<String> claimsRoles = new ArrayList<>();
        for (String role : roles) {
            if (role != null && !role.isBlank()) {
                claimsRoles.add(role.startsWith("ROLE_") ? role : "ROLE_" + role);
            }
        }

        return Jwts.builder()
                .subject(subject)
                .claim("usuarioId", UUID.randomUUID().toString())
                .claim("rol", claimsRoles.isEmpty() ? "SISTEMA" : claimsRoles.get(0).replace("ROLE_", ""))
                .claim("roles", claimsRoles.isEmpty() ? List.of("ROLE_SISTEMA") : claimsRoles)
                .issuedAt(ahora)
                .expiration(expiracion)
                .signWith(getSigningKey())
                .compact();
    }

    public String obtenerUsername(String token) {
        return parseClaims(token).getSubject();
    }

    public UUID obtenerUsuarioId(String token) {
        Object value = parseClaims(token).get("usuarioId");
        if (value == null) {
            return null;
        }
        return UUID.fromString(value.toString());
    }

    public List<String> obtenerRoles(String token) {
        Object value = parseClaims(token).get("roles");
        if (value instanceof List<?> roles) {
            List<String> resultado = new ArrayList<>();
            for (Object role : roles) {
                if (role != null) {
                    String normalized = RoleNormalizer.role(role.toString());
                    if (normalized != null) {
                        resultado.add(normalized);
                    }
                }
            }
            return resultado;
        }
        String rol = parseClaims(token).get("rol", String.class);
        String normalized = RoleNormalizer.role(rol);
        return normalized == null ? List.of() : List.of(normalized);
    }

    public boolean validarToken(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
