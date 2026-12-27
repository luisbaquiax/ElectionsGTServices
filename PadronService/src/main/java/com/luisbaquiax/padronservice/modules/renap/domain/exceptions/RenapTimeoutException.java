package com.luisbaquiax.padronservice.modules.renap.domain.exceptions;

import com.luisbaquiax.padronservice.modules.shared.application.api.errors.ExternalServiceTimeoutException;

/** RENAP no respondió dentro del tiempo configurado. */
public class RenapTimeoutException extends ExternalServiceTimeoutException {

    public static final String CODE = "renap-tiempo-agotado";

    public RenapTimeoutException(Throwable causa) {
        super(
                CODE,
                "El registro de ciudadanos no respondió a tiempo. Intente de nuevo más tarde.",
                causa);
    }
}
