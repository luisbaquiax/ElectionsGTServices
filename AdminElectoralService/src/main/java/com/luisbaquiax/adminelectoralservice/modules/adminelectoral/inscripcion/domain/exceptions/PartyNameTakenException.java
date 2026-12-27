package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.exceptions;

import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.ConflictException;

/** Código {@value #CODE}. */
public class PartyNameTakenException extends ConflictException {

    public static final String CODE = "partido-nombre-repetido";

    public PartyNameTakenException() {
        super(CODE, "Ya existe un partido activo con ese nombre en la elección.");
    }
}
