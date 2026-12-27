package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.exceptions;

import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.ConflictException;

/** La elección no puede pasar a ese estado. */
public class TransitionNotAllowedException extends ConflictException {

    public static final String CODE = "transicion-no-permitida";

    public TransitionNotAllowedException(String detalle) {
        super(CODE, detalle);
    }
}
