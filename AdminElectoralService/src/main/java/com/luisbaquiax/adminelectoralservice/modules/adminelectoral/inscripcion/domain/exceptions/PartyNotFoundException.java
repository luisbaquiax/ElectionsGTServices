package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.exceptions;

import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.NotFoundException;

/** Código {@value #CODE}. */
public class PartyNotFoundException extends NotFoundException {

    public static final String CODE = "partido-no-encontrado";

    public PartyNotFoundException() {
        super(CODE, "El partido no existe.");
    }
}
