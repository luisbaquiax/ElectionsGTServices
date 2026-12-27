package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.exceptions;

import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.ConflictException;

/** El ciudadano ya tiene una candidatura activa en la elección. */
public class CandidateAlreadyRegisteredException extends ConflictException {

    public static final String CODE = "candidato-repetido";

    public CandidateAlreadyRegisteredException() {
        super(CODE, "El ciudadano ya tiene una candidatura activa en la elección.");
    }
}
