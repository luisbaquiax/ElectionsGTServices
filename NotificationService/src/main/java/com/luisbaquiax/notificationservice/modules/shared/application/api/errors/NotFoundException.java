package com.luisbaquiax.notificationservice.modules.shared.application.api.errors;

/** El recurso solicitado no existe. */
public class NotFoundException extends ElectionsException {

    public NotFoundException(String code, String message) {
        super(ErrorType.NOT_FOUND, code, message);
    }
}
