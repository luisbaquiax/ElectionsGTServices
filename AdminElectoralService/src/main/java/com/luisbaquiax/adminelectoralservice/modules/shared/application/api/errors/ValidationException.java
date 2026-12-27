package com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors;

/** La entrada no tiene un formato o valor válido. */
public class ValidationException extends ElectionsException {

    public ValidationException(String code, String message) {
        super(ErrorType.VALIDATION, code, message);
    }
}
