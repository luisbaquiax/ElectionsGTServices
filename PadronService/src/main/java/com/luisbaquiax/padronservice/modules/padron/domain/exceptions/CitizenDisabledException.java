package com.luisbaquiax.padronservice.modules.padron.domain.exceptions;

import com.luisbaquiax.padronservice.modules.shared.application.api.errors.BusinessRuleException;

/** El ciudadano está inhabilitado en el registro de ciudadanos. */
public class CitizenDisabledException extends BusinessRuleException {

    public static final String CODE = "ciudadano-inhabilitado";

    public CitizenDisabledException() {
        super(CODE, "El ciudadano está inhabilitado en el registro de ciudadanos.");
    }
}
