package com.luisbaquiax.adminelectoralservice.modules.files.domain.exceptions;

import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.ExternalServiceException;

/** El almacenamiento de objetos no está disponible. */
public class StorageUnavailableException extends ExternalServiceException {

    public static final String CODE = "almacenamiento-no-disponible";

    public StorageUnavailableException(Throwable causa) {
        super(
                CODE,
                "El almacenamiento no está disponible. Intente de nuevo más tarde.",
                null,
                causa);
    }
}
