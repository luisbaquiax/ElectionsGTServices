package com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors;

/** La identidad es válida, pero no tiene permiso para la operación. */
public class ForbiddenException extends ElectionsException {

    public ForbiddenException(String code, String message) {
        super(ErrorType.FORBIDDEN, code, message);
    }
}
