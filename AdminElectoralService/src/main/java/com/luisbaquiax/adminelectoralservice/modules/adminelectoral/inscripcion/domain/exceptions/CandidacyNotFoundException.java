package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.exceptions;

import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.NotFoundException;

/** La candidatura no existe. */
public class CandidacyNotFoundException extends NotFoundException {

    public static final String CODE = "candidatura-no-encontrada";

    public CandidacyNotFoundException() {
        super(CODE, "La candidatura no existe.");
    }
}
