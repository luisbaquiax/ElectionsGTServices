package com.luisbaquiax.users.modules.users.usecases.consultarcontacto.application;

import com.luisbaquiax.users.modules.users.application.port.out.IUsuarioRepository;
import com.luisbaquiax.users.modules.users.domain.exceptions.AccountNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Correo de un ciudadano, para el servicio que le envía las notificaciones. */
@Service
@RequiredArgsConstructor
public class ConsultarContactoUseCase {

    private final IUsuarioRepository usuarios;

    @Transactional(readOnly = true)
    public ConsultarContactoResult ejecutar(ConsultarContactoQuery query) {
        return usuarios.buscarPorCui(query.cui())
                .map(ConsultarContactoResult::desde)
                .orElseThrow(AccountNotFoundException::new);
    }
}
