package com.luisbaquiax.notificationservice.modules.notifications.domain.exceptions;

import com.luisbaquiax.notificationservice.modules.shared.application.api.errors.ConflictException;

/** Solo se reintenta una notificación FALLIDA. */
public class NotificationNotRetryableException extends ConflictException {

    public static final String CODE = "notificacion-no-reintentable";

    public NotificationNotRetryableException() {
        super(CODE, "Solo se puede reintentar una notificación FALLIDA.");
    }
}
