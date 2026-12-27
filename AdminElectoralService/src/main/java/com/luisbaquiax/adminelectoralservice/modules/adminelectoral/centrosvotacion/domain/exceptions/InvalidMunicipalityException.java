package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.exceptions;

import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.BusinessRuleException;

/** El municipio no existe o no pertenece al departamento. */
public class InvalidMunicipalityException extends BusinessRuleException {

    public static final String CODE = "municipio-invalido";

    public InvalidMunicipalityException() {
        super(CODE, "El municipio no existe o no pertenece al departamento.");
    }
}
