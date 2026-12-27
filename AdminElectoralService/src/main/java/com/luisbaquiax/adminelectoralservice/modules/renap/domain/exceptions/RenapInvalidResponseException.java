package com.luisbaquiax.adminelectoralservice.modules.renap.domain.exceptions;

import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.ExternalServiceException;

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
