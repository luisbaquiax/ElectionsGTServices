package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.exceptions;

import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.ConflictException;

/** Código {@value #CODE}. */
public class PartyAcronymTakenException extends ConflictException {

    public static final String CODE = "partido-siglas-repetidas";

    public PartyAcronymTakenException() {
        super(CODE, "Ya existe un partido activo con esas siglas en la elección.");
    }
}
