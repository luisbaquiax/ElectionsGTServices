package com.luisbaquiax.padronservice.modules.padron.domain.exceptions;

import com.luisbaquiax.padronservice.modules.shared.application.api.errors.NotFoundException;

/** No está empadronado en la elección. */
public class RegistrationNotFoundException extends NotFoundException {

    public static final String CODE = "empadronamiento-no-encontrado";

    public RegistrationNotFoundException() {
        super(CODE, "No está empadronado en la elección.");
    }
}
