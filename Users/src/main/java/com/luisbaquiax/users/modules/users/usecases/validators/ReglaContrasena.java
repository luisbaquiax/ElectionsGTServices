package com.luisbaquiax.users.modules.users.usecases.validators;

import com.luisbaquiax.users.modules.users.domain.exceptions.InvalidPasswordException;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

/** Reglas de toda contraseña nueva, sea de un ciudadano o del personal precargado. */
@Component
public class ReglaContrasena {

    private static final int CARACTERES_MINIMOS = 8;
    /** BCrypt no admite más: el límite es en bytes, y una tilde ocupa dos. */
    private static final int BYTES_MAXIMOS = 72;

    public void validar(String contrasena) {
        if (contrasena == null
                || contrasena.isBlank()
                || contrasena.length() < CARACTERES_MINIMOS)
            throw new InvalidPasswordException("La contraseña debe tener al menos 8 caracteres.");
        if (contrasena.getBytes(StandardCharsets.UTF_8).length > BYTES_MAXIMOS)
            throw new InvalidPasswordException("La contraseña no puede superar 72 bytes.");
    }
}
