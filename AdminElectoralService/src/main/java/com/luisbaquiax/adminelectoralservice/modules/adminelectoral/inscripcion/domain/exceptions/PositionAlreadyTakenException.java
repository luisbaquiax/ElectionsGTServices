package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.exceptions;

import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.ConflictException;

/** El partido ya tiene una candidatura activa a ese cargo. */
public class PositionAlreadyTakenException extends ConflictException {

    public static final String CODE = "cargo-ya-ocupado";

    public PositionAlreadyTakenException() {
        super(CODE, "El partido ya tiene una candidatura activa a ese cargo.");
    }
}
