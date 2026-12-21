package com.sa.elecciones.integrations.renap.api;

public class IntegrationException extends RuntimeException {
    public enum FailureType {
        UPSTREAM_RESPONSE,
        CONNECTION_FAILURE,
        TIMEOUT
    }

    private final FailureType failureType;
    private final Integer upstreamStatusCode;
    private final String retryAfter;

    public IntegrationException(
            String message,
            Throwable cause
    ) {
        this(message, cause, FailureType.CONNECTION_FAILURE, null, null);
    }

    public IntegrationException(
            String message,
            Throwable cause,
            FailureType failureType,
            Integer upstreamStatusCode,
            String retryAfter
    ) {
        super(message, cause);
        this.failureType = failureType;
        this.upstreamStatusCode = upstreamStatusCode;
        this.retryAfter = retryAfter;
    }

    public FailureType failureType() {
        return failureType;
    }

    public Integer upstreamStatusCode() {
        return upstreamStatusCode;
    }

    public String retryAfter() {
        return retryAfter;
    }
}
