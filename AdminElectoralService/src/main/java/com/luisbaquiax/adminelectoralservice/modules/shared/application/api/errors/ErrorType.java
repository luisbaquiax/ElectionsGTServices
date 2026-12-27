package com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors;

/** Tipo semántico de un error. No conoce HTTP: la traducción ocurre en el handler global. */
public enum ErrorType {

    VALIDATION,
    UNAUTHENTICATED,
    FORBIDDEN,
    NOT_FOUND,
    CONFLICT,
    BUSINESS_RULE,
    EXTERNAL_SERVICE_UNAVAILABLE,
    EXTERNAL_SERVICE_TIMEOUT
}
