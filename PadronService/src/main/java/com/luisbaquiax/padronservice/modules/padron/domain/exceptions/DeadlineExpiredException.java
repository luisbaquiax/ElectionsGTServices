package com.luisbaquiax.padronservice.modules.padron.domain.exceptions;

import com.luisbaquiax.padronservice.modules.shared.application.api.errors.ConflictException;

/** Venció el plazo de empadronamiento. */
public class DeadlineExpiredException extends ConflictException {

    public static final String CODE = "plazo-vencido";

    public DeadlineExpiredException() {
        super(CODE, "Venció el plazo de empadronamiento.");
    }
}
