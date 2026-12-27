package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.domain.exceptions;

import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.BusinessRuleException;

/** El CUI no existe en el registro de ciudadanos. */
public class CitizenNotFoundException extends BusinessRuleException {

    public static final String CODE = "ciudadano-no-encontrado";

    public CitizenNotFoundException() {
        super(CODE, "El CUI no existe en el registro de ciudadanos.");
    }
}
