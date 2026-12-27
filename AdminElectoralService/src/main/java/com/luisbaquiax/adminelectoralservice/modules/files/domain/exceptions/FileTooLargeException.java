package com.luisbaquiax.adminelectoralservice.modules.files.domain.exceptions;

import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.ValidationException;

/** El archivo supera el tamaño permitido para su uso. */
public class FileTooLargeException extends ValidationException {

    public static final String CODE = "archivo-demasiado-grande";

    public FileTooLargeException(int megabytes) {
        super(CODE, "El archivo supera el máximo de " + megabytes + " MB.");
    }
}
