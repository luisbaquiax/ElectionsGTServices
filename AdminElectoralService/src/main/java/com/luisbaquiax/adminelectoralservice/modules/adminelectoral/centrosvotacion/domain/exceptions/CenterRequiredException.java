package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.exceptions;

import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.ConflictException;

/** Es el único centro de un municipio con candidaturas a alcaldía activas. */
public class CenterRequiredException extends ConflictException {

    public static final String CODE = "centro-requerido";

    public CenterRequiredException() {
        super(CODE, "Es el único centro de un municipio con candidaturas a alcaldía activas.");
    }
}
