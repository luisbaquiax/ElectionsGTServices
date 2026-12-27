package com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors;

/** Un servicio externo no respondió dentro del tiempo máximo configurado. */
public class ExternalServiceTimeoutException extends ExternalServiceException {

    public ExternalServiceTimeoutException(String code, String message, Throwable cause) {
        super(ErrorType.EXTERNAL_SERVICE_TIMEOUT, code, message, null, cause);
    }
}
