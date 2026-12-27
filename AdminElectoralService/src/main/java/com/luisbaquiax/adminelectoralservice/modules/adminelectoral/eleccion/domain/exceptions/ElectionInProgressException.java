package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.exceptions;

import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.ConflictException;

/** Ya existe una elección que no se ha publicado. */
public class ElectionInProgressException extends ConflictException {

    public static final String CODE = "eleccion-en-curso";

    public ElectionInProgressException() {
        super(CODE, "Ya existe una elección que no se ha publicado.");
    }
}
