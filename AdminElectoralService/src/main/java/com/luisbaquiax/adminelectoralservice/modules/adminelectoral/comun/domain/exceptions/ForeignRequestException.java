package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.domain.exceptions;

import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.ForbiddenException;

/** La solicitud pertenece a otro representante. */
public class ForeignRequestException extends ForbiddenException {

    public static final String CODE = "solicitud-ajena";

    public ForeignRequestException() {
        super(CODE, "La solicitud pertenece a otro representante.");
    }
}
