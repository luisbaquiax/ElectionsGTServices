package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.exceptions;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.ConflictException;

/** La solicitud solo se corrige en OBSERVADO. */
public class RequestNotEditableException extends ConflictException {

    public static final String CODE = "solicitud-no-editable";

    public RequestNotEditableException(EstadoSolicitud actual) {
        super(CODE, "La solicitud está en " + actual + " y solo se corrige en OBSERVADO.");
    }
}
