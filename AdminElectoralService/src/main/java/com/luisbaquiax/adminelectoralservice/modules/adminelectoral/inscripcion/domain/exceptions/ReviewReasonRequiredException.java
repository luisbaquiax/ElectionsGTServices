package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.exceptions;

import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.ValidationException;

/** Debe indicar el motivo para observar o rechazar. */
public class ReviewReasonRequiredException extends ValidationException {

    public static final String CODE = "motivo-obligatorio";

    public ReviewReasonRequiredException() {
        super(CODE, "Debe indicar el motivo para observar o rechazar.");
    }
}
