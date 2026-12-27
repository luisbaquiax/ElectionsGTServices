package com.luisbaquiax.users.modules.users.usecases.registrar.application;

import com.luisbaquiax.electionsgt.eventos.mensajeria.publicacion.RegistroOutbox;
import com.luisbaquiax.users.modules.shared.Cui;
import com.luisbaquiax.users.modules.users.application.api.events.CuentaRegistrada;
import com.luisbaquiax.users.modules.users.application.port.out.IUsuarioRepository;
import com.luisbaquiax.users.modules.users.domain.models.Usuario;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

/** Parte transaccional del registro, con el ciudadano ya verificado en RENAP. */
@Component
@RequiredArgsConstructor
public class RegistrarCiudadanoTransaccion {

    private final IUsuarioRepository usuarios;
    private final RegistroOutbox outbox;
    private final Clock reloj;

    /**
     * Guarda la cuenta y su evento en la misma transacción: se confirman ambos o ninguno.
     * El publicador del outbox lo envía después a RabbitMQ.
     */
    @Transactional
    public RegistrarCiudadanoResult registrar(Cui cui, String correo, String passwordHash) {
        Usuario usuario = usuarios.guardar(Usuario.registrarCiudadano(
                cui,
                correo,
                passwordHash,
                reloj.instant()));
        outbox.registrar(
                CuentaRegistrada.TIPO,
                usuario.id(),
                usuario.creadoEn(),
                new CuentaRegistrada(usuario.id(), usuario.correo(), usuario.creadoEn()));
        return RegistrarCiudadanoResult.desde(usuario);
    }
}
