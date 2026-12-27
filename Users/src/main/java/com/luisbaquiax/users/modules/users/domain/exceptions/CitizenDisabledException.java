package com.luisbaquiax.users.modules.users.domain.exceptions;

import com.luisbaquiax.users.modules.shared.application.api.errors.BusinessRuleException;

/** El ciudadano no está habilitado en RENAP. */
public class CitizenDisabledException extends BusinessRuleException {

    public static final String CODE = "ciudadano-inhabilitado";

    public CitizenDisabledException() {
        super(CODE, "El ciudadano no está habilitado en RENAP.");
    }
}
