package com.luisbaquiax.padronservice.modules.padron.usecases.empadronar.application;

import com.luisbaquiax.padronservice.modules.padron.application.port.out.IPadronRepository;
import com.luisbaquiax.padronservice.modules.padron.domain.exceptions.AlreadyRegisteredToVoteException;
import com.luisbaquiax.padronservice.modules.padron.domain.models.EleccionReferencia;
import com.luisbaquiax.padronservice.modules.shared.Cui;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Clock;

/** Reglas que se comprueban antes de iniciar la SAGA. */
@Component
@RequiredArgsConstructor
class EmpadronarValidator {

    private final IPadronRepository padron;
    private final Clock reloj;

    void validar(EleccionReferencia eleccion, Cui ciudadano) {
        eleccion.exigirEmpadronamiento(reloj.instant());
        if (padron.existe(eleccion.id(), ciudadano))
            throw new AlreadyRegisteredToVoteException();
    }
}
