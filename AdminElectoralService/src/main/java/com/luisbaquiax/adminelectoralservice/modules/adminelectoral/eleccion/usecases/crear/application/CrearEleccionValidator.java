package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.usecases.crear.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.application.port.out.IEleccionRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.exceptions.ElectionCodeTakenException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.exceptions.ElectionInProgressException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Las comprobaciones dan un error claro; las restricciones de la base son la garantía. */
@Component
@RequiredArgsConstructor
public class CrearEleccionValidator {

    private final IEleccionRepository elecciones;

    public void validar(CrearEleccionCommand command) {
        if (elecciones.buscar(command.codigo()).isPresent())
            throw new ElectionCodeTakenException();
        if (elecciones.existeSinPublicar())
            throw new ElectionInProgressException();
    }
}
