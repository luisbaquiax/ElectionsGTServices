package com.luisbaquiax.users.modules.users.domain.exceptions;

import com.luisbaquiax.users.modules.shared.application.api.errors.BusinessRuleException;

/** El CUI no existe en RENAP. */
public class CitizenNotFoundException extends BusinessRuleException {

    public static final String CODE = "ciudadano-no-encontrado";

    public CitizenNotFoundException() {
        super(CODE, "El CUI no existe en RENAP.");
    }
}
