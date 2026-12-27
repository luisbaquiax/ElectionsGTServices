package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.usecases.crear.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.application.port.out.IEleccionRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.models.Calendario;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.models.Eleccion;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

/** Crea una elección en CONFIGURACION. */
@Service
@RequiredArgsConstructor
public class CrearEleccionUseCase {

    private final IEleccionRepository elecciones;
    private final CrearEleccionValidator validator;
    private final Clock reloj;

    @Transactional
    public CrearEleccionResult ejecutar(CrearEleccionCommand command) {
        Calendario calendario = command.calendario();
        validator.validar(command);
        Eleccion creada = elecciones.guardar(Eleccion.nueva(
                command.codigo(),
                command.nombre(),
                calendario,
                reloj.instant()));
        return CrearEleccionResult.desde(creada);
    }
}
