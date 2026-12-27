package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.exceptions;

import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.ConflictException;

/** Venció el plazo del trámite. */
public class DeadlineExpiredException extends ConflictException {

    public static final String CODE = "plazo-vencido";

    public DeadlineExpiredException(String tramite) {
        super(CODE, "Venció el plazo de " + tramite + ".");
    }
}
