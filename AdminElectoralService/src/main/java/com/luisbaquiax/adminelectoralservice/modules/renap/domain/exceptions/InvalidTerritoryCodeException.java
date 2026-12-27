package com.luisbaquiax.adminelectoralservice.modules.renap.domain.exceptions;

import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.ValidationException;

/** El código de departamento o municipio no tiene el formato esperado. */
public class InvalidTerritoryCodeException extends ValidationException {

    public static final String CODE = "codigo-territorial-invalido";

    public InvalidTerritoryCodeException(String mensaje) {
        super(CODE, mensaje);
    }
}
