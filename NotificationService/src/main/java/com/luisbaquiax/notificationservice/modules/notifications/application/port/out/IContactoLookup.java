package com.luisbaquiax.notificationservice.modules.notifications.application.port.out;

import com.luisbaquiax.notificationservice.modules.shared.application.api.errors.ExternalServiceException;

import java.util.Optional;

/** El correo de una cuenta, que pertenece a Users. */
public interface IContactoLookup {

    /**
     * Vacío si no hay una cuenta con ese CUI. Lanza {@code ExternalServiceException} si Users no
     * responde. No llamarlo dentro de una transacción.
     */
    Optional<String> buscarCorreo(String cui);
}
