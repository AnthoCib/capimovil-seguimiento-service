package com.capimovil.app.integration.usuarios;

public class IntegracionUsuariosException extends RuntimeException {

    public IntegracionUsuariosException(String message) {
        super(message);
    }

    public IntegracionUsuariosException(String message, Throwable cause) {
        super(message, cause);
    }
}
