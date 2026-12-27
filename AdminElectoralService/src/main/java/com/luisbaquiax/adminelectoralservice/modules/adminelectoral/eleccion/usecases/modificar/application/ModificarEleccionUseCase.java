package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.usecases.modificar.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.application.port.out.IEleccionRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.exceptions.ElectionNotFoundException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.models.Calendario;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.models.Eleccion;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

/** Modifica el nombre y el calendario; la elección valida su estado y su versión. */
@Service
@RequiredArgsConstructor
public class ModificarEleccionUseCase {

    private final IEleccionRepository elecciones;
    private final Clock reloj;

    @Transactional
    public ModificarEleccionResult ejecutar(ModificarEleccionCommand command) {
        Calendario calendario = command.calendario();
        Eleccion eleccion = elecciones.bloquear(command.codigo())
                .orElseThrow(ElectionNotFoundException::new);
        Eleccion modificada = elecciones.guardar(eleccion.modificar(
                command.nombre(),
                calendario,
                command.version(),
                reloj.instant()));
        return ModificarEleccionResult.desde(modificada);
    }
}
