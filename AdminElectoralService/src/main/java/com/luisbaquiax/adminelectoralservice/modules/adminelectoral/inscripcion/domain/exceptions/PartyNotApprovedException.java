package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.exceptions;

import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.BusinessRuleException;

/** No representa a un partido aprobado en la elección. */
public class PartyNotApprovedException extends BusinessRuleException {

    public static final String CODE = "partido-no-aprobado";

    public PartyNotApprovedException() {
        super(CODE, "No representa a un partido aprobado en la elección.");
    }
}
