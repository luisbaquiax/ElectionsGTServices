package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.exceptions;

import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.ConflictException;

/** Ya existe una elección con ese código. */
public class ElectionCodeTakenException extends ConflictException {

    public static final String CODE = "eleccion-codigo-repetido";

    public ElectionCodeTakenException() {
        super(CODE, "Ya existe una elección con ese código.");
    }
}
