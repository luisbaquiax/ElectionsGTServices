package com.luisbaquiax.notificationservice.modules.notifications.domain.exceptions;

import com.luisbaquiax.notificationservice.modules.shared.application.api.errors.ExternalServiceException;

/** Users no está disponible o respondió de forma inesperada. */
public class UsersUnavailableException extends ExternalServiceException {

    public static final String CODE = "users-no-disponible";

    public UsersUnavailableException(Throwable cause) {
        super(CODE, "El servicio de usuarios no está disponible.", null, cause);
    }
}
