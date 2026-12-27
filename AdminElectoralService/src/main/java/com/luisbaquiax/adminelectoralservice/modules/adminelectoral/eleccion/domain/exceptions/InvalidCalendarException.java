package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.exceptions;

import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.ValidationException;

/** El calendario no respeta el orden de los plazos. */
public class InvalidCalendarException extends ValidationException {

    public static final String CODE = "calendario-invalido";

    public InvalidCalendarException(String detalle) {
        super(CODE, detalle);
    }
}
