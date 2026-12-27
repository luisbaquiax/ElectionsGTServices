package com.luisbaquiax.adminelectoralservice.modules.files.domain.exceptions;

import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.ValidationException;

/** El archivo no tiene contenido. */
public class EmptyFileException extends ValidationException {

    public static final String CODE = "archivo-vacio";

    public EmptyFileException() {
        super(CODE, "El archivo está vacío.");
    }
}
