package com.luisbaquiax.adminelectoralservice.modules.renap.domain.exceptions;

import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.ExternalServiceException;

import java.time.Duration;

/** RENAP no está disponible; {@code espera} viene de su cabecera Retry-After, si la envía. */
public class RenapUnavailableException extends ExternalServiceException {

    public static final String CODE = "renap-no-disponible";

    public RenapUnavailableException(Duration espera, Throwable causa) {
        super(
                CODE,
                "El registro de ciudadanos no está disponible. Intente de nuevo más tarde.",
                espera,
                causa);
    }
}
