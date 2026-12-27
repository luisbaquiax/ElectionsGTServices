package com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors;

/** La operación choca con el estado actual de los datos. */
public class ConflictException extends ElectionsException {

    public ConflictException(String code, String message) {
        super(ErrorType.CONFLICT, code, message);
    }
}
