package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.exceptions;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.ConflictException;

/** Un revisor solo resuelve solicitudes pendientes. */
public class ReviewNotAllowedException extends ConflictException {

    public static final String CODE = "revision-no-permitida";

    public ReviewNotAllowedException(EstadoSolicitud actual, EstadoSolicitud destino) {
        super(CODE, "Un revisor no puede pasar una solicitud de " + actual + " a " + destino + ".");
    }
}
