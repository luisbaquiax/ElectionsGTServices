package com.luisbaquiax.notificationservice.modules.notifications.domain.exceptions;

import com.luisbaquiax.notificationservice.modules.shared.application.api.errors.NotFoundException;

/** La notificación no existe. */
public class NotificationNotFoundException extends NotFoundException {

    public static final String CODE = "notificacion-no-encontrada";

    public NotificationNotFoundException() {
        super(CODE, "La notificación no existe.");
    }
}
