package com.luisbaquiax.padronservice.modules.padron.domain.exceptions;

import com.luisbaquiax.padronservice.modules.shared.application.api.errors.BusinessRuleException;

/** El ciudadano no tendrá 18 años al inicio de la jornada. */
public class CitizenUnderageException extends BusinessRuleException {

    public static final String CODE = "ciudadano-menor-de-edad";

    public CitizenUnderageException() {
        super(CODE, "El ciudadano no tendrá 18 años al inicio de la jornada.");
    }
}
