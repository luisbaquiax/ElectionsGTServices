package com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors;

/** Base de los errores controlados. Cada subclase fija su tipo; el código identifica el caso. */
public abstract class ElectionsException extends RuntimeException {

    private final ErrorType type;
    private final String code;

    protected ElectionsException(ErrorType type, String code, String message) {
        this(type, code, message, null);
    }

    protected ElectionsException(
            ErrorType type,
            String code,
            String message,
            Throwable cause) {

        super(message, cause);
        this.type = type;
        this.code = code;
    }

    public ErrorType getType() {
        return type;
    }

    /** Código estable para el cliente, por ejemplo {@code cuenta-ya-registrada}. */
    public String getCode() {
        return code;
    }
}
