package com.luisbaquiax.adminelectoralservice.modules.files.domain.exceptions;

import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.BusinessRuleException;

/** Solo las imágenes pueden ser públicas. */
public class FileNotPublishableException extends BusinessRuleException {

    public static final String CODE = "archivo-no-publicable";

    public FileNotPublishableException() {
        super(CODE, "Los documentos no se pueden publicar.");
    }
}
