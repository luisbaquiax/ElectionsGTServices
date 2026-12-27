package com.luisbaquiax.users.modules.users.usecases.precargar.application;

import com.luisbaquiax.users.modules.users.application.port.out.IPasswordHasher;
import com.luisbaquiax.users.modules.users.application.port.out.IUsuarioRepository;
import com.luisbaquiax.users.modules.users.domain.models.Usuario;
import com.luisbaquiax.users.modules.users.usecases.validators.ReglaContrasena;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

/** Crea una cuenta de administrador o revisor; si ya existe, no la modifica. */
@Service
@RequiredArgsConstructor
public class PrecargarPersonalUseCase {

    private final IUsuarioRepository usuarios;
    private final IPasswordHasher passwordHasher;
    private final ReglaContrasena contrasena;
    private final Clock reloj;

    /** Devuelve {@code true} solo si creó la cuenta. */
    @Transactional
    public boolean ejecutar(PrecargarPersonalCommand command) {
        if (usuarios.existePorUsername(command.username()))
            return false;
        contrasena.validar(command.contrasena());
        usuarios.guardar(Usuario.crearPersonal(
                command.username(),
                command.correo(),
                passwordHasher.hash(command.contrasena()),
                command.rol(),
                reloj.instant()));
        return true;
    }
}
