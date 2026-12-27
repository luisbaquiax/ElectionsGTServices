package com.luisbaquiax.users.modules.users.domain.exceptions;

import com.luisbaquiax.users.modules.shared.application.api.errors.NotFoundException;

/** No hay una cuenta con ese CUI. */
public class AccountNotFoundException extends NotFoundException {

    public static final String CODE = "cuenta-no-encontrada";

    public AccountNotFoundException() {
        super(CODE, "No hay una cuenta registrada con ese CUI.");
    }
}
