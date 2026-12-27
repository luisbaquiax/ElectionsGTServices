package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.exceptions;

import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.BusinessRuleException;

/** Faltan requisitos para programar la elección. */
public class ElectionIncompleteException extends BusinessRuleException {

    public static final String CODE = "eleccion-incompleta";

    public ElectionIncompleteException(String faltantes) {
        super(CODE, "Para programar la elección falta: " + faltantes + ".");
    }
}
