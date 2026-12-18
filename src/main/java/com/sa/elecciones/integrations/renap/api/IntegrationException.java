package com.sa.elecciones.integrations.renap.api;

public class IntegrationException extends RuntimeException {

    public IntegrationException(
            String message,
            Throwable cause
    ) {
        super(message, cause);
    }
}