package com.luisbaquiax.padronservice.modules.renap.domain.exceptions;

import com.luisbaquiax.padronservice.modules.shared.application.api.errors.ExternalServiceException;

/** RENAP respondió, pero con datos vacíos o incompletos. */
public class RenapInvalidResponseException extends ExternalServiceException {

    public static final String CODE = "renap-respuesta-invalida";

    public RenapInvalidResponseException() {
        super(
                CODE,
                "El registro de ciudadanos devolvió una respuesta inesperada.",
                null,
                null);
    }
}
