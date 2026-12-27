package com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors;

import java.time.Duration;
import java.util.Optional;

/** Un servicio externo no está disponible o respondió de forma inesperada. */
public class ExternalServiceException extends ElectionsException {

    private final Duration retryAfter;

    public ExternalServiceException(
            String code,
            String message,
            Duration retryAfter,
            Throwable cause) {

        this(ErrorType.EXTERNAL_SERVICE_UNAVAILABLE, code, message, retryAfter, cause);
    }

    protected ExternalServiceException(
            ErrorType type,
            String code,
            String message,
            Duration retryAfter,
            Throwable cause) {

        super(type, code, message, cause);
        this.retryAfter = retryAfter;
    }

    /** Espera sugerida por el servicio externo antes de reintentar, si la indicó. */
    public Optional<Duration> getRetryAfter() {
        return Optional.ofNullable(retryAfter);
    }
}
