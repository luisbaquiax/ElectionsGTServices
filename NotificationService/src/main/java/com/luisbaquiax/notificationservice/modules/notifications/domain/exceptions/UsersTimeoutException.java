package com.luisbaquiax.notificationservice.modules.notifications.domain.exceptions;

import com.luisbaquiax.notificationservice.modules.shared.application.api.errors.ExternalServiceTimeoutException;

/** Users no respondió dentro del tiempo máximo. */
public class UsersTimeoutException extends ExternalServiceTimeoutException {

    public static final String CODE = "users-tiempo-agotado";

    public UsersTimeoutException(Throwable cause) {
        super(CODE, "El servicio de usuarios no respondió a tiempo.", cause);
    }
}
