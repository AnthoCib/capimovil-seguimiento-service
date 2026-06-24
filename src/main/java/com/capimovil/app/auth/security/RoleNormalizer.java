package com.capimovil.app.auth.security;

import java.util.Locale;

public final class RoleNormalizer {

    private RoleNormalizer() {
    }

    public static String role(String value) {
        String code = code(value);
        return code == null ? null : "ROLE_" + code;
    }

    public static String code(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        String code = value.trim().toUpperCase(Locale.ROOT);
        while (code.startsWith("ROLE_")) {
            code = code.substring("ROLE_".length());
        }
        if ("PADRE".equals(code)) {
            return "PADRE_FAMILIA";
        }
        return code;
    }
}
