package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.exceptions;

import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.ValidationException;

/** El municipio no corresponde al cargo. */
public class MunicipalityMismatchException extends ValidationException {

    public static final String CODE = "municipio-no-corresponde";

    public MunicipalityMismatchException(String detalle) {
        super(CODE, detalle);
    }
}
