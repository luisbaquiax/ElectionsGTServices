package com.luisbaquiax.adminelectoralservice.modules.files.domain.exceptions;

import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.NotFoundException;

/** El archivo no existe, o es privado y se pidió como público. */
public class StoredFileNotFoundException extends NotFoundException {

    public static final String CODE = "archivo-no-encontrado";

    public StoredFileNotFoundException() {
        super(CODE, "El archivo no existe.");
    }
}
