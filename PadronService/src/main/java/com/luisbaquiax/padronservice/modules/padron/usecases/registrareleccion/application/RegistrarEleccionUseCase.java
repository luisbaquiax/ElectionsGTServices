package com.luisbaquiax.padronservice.modules.padron.usecases.registrareleccion.application;

import com.luisbaquiax.padronservice.modules.padron.application.port.out.IEleccionRepository;
import com.luisbaquiax.padronservice.modules.padron.domain.models.EleccionReferencia;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/** Guarda la copia local que habilita el empadronamiento. */
@Service
@RequiredArgsConstructor
public class RegistrarEleccionUseCase {

    private final IEleccionRepository elecciones;

    /** MANDATORY: corre en la transacción del consumidor, junto con {@code processed_event}. */
    @Transactional(propagation = Propagation.MANDATORY)
    public void ejecutar(RegistrarEleccionCommand command) {
        elecciones.guardar(new EleccionReferencia(
                command.eleccionId(),
                command.codigo(),
                command.nombre(),
                command.limiteEmpadronamiento(),
                command.inicioJornada()));
    }
}
