package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.exceptions;

import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.ConflictException;

/** Ya existe una mesa con ese código en el centro. */
public class TableCodeTakenException extends ConflictException {

    public static final String CODE = "mesa-codigo-repetido";

    public TableCodeTakenException() {
        super(CODE, "Ya existe una mesa con ese código en el centro.");
    }
}
