package com.luisbaquiax.adminelectoralservice.modules.files.domain.exceptions;

import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.ExternalServiceTimeoutException;

/** El almacenamiento de objetos no respondió dentro del tiempo configurado. */
public class StorageTimeoutException extends ExternalServiceTimeoutException {

    public static final String CODE = "almacenamiento-tiempo-agotado";

    public StorageTimeoutException(Throwable causa) {
        super(
                CODE,
                "El almacenamiento no respondió a tiempo. Intente de nuevo más tarde.",
                causa);
    }
}
