package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.exceptions;

import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.BusinessRuleException;

/** Su municipio de residencia no tiene centros de votación en la elección. */
public class ResidenceWithoutCentersException extends BusinessRuleException {

    public static final String CODE = "municipio-sin-centros";

    public ResidenceWithoutCentersException() {
        super(CODE, "Su municipio de residencia no tiene centros de votación en la elección.");
    }
}
