package com.luisbaquiax.padronservice.modules.padron.domain.exceptions;

import com.luisbaquiax.padronservice.modules.shared.application.api.errors.ConflictException;

/** Tiene otra solicitud sin terminar, en curso o en compensación, para la misma elección. */
public class RegistrationInProgressException extends ConflictException {

    public static final String CODE = "empadronamiento-en-curso";

    public RegistrationInProgressException() {
        super(CODE, "Ya tiene una solicitud en curso para esta elección. Espere a que termine.");
    }
}
