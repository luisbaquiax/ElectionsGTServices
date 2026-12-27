package com.luisbaquiax.users.modules.users.usecases.registrar.application;

import com.luisbaquiax.users.modules.shared.Cui;
import com.luisbaquiax.users.modules.users.application.port.out.IPasswordHasher;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Autorregistro de un ciudadano. Valida y consulta RENAP antes de escribir;
 * la escritura ocurre en {@link RegistrarCiudadanoTransaccion}.
 */
@Service
@RequiredArgsConstructor
public class RegistrarCiudadanoUseCase {

    private final RegistrarCiudadanoValidator validator;
    private final IPasswordHasher passwordHasher;
    private final RegistrarCiudadanoTransaccion transaccion;

    /** Sin @Transactional a propósito: RENAP retendría una conexión (ADR 0004). */
    public RegistrarCiudadanoResult ejecutar(RegistrarCiudadanoCommand command) {
        Cui cui = new Cui(command.cui());
        validator.validarCuenta(cui, command.contrasena());
        validator.validarEnRenap(cui);
        return transaccion.registrar(
                cui,
                command.correo().trim(),
                passwordHasher.hash(command.contrasena()));
    }
}
