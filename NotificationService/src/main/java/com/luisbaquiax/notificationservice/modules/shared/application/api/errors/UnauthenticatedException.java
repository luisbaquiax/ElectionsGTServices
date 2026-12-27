package com.luisbaquiax.notificationservice.modules.shared.application.api.errors;

/** No se pudo comprobar la identidad de quien hace la solicitud. */
public class UnauthenticatedException extends ElectionsException {

    public UnauthenticatedException(String code, String message) {
        super(ErrorType.UNAUTHENTICATED, code, message);
    }
}
