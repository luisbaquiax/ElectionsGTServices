package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.domain.exceptions;

import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.BusinessRuleException;

/** El ciudadano no tendrá 18 años al inicio de la jornada. */
public class CitizenUnderageException extends BusinessRuleException {

    public static final String CODE = "ciudadano-menor-de-edad";

    public CitizenUnderageException() {
        super(CODE, "El ciudadano no tendrá 18 años al inicio de la jornada.");
    }
}
