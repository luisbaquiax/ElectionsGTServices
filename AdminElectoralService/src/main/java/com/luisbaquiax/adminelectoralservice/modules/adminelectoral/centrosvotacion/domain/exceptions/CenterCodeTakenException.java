package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.exceptions;

import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.ConflictException;

/** Ya existe un centro con ese código en la elección. */
public class CenterCodeTakenException extends ConflictException {

    public static final String CODE = "centro-codigo-repetido";

    public CenterCodeTakenException() {
        super(CODE, "Ya existe un centro con ese código en la elección.");
    }
}
