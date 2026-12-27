package com.luisbaquiax.votingservice.modules.voting.usecases.emitirvoto.application;

import com.luisbaquiax.votingservice.modules.shared.Cui;
import com.luisbaquiax.votingservice.modules.voting.application.port.out.IPadronRepository;
import com.luisbaquiax.votingservice.modules.voting.application.port.out.IParticipacionRepository;
import com.luisbaquiax.votingservice.modules.voting.domain.exceptions.AlreadyVotedException;
import com.luisbaquiax.votingservice.modules.voting.domain.exceptions.NotRegisteredToVoteException;
import com.luisbaquiax.votingservice.modules.voting.domain.models.EleccionReferencia;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Votante;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Reglas del voto, en el orden en que se aplican. La primera va antes que todas: un reintento
 * responde lo mismo aunque cambie el voto o termine la jornada. La jornada la comprueba después
 * {@code EleccionReferencia}.
 */
@Component
@RequiredArgsConstructor
public class EmitirVotoValidator {

    private final IPadronRepository padron;
    private final IParticipacionRepository participaciones;

    public void validarQueNoHayaVotado(EleccionReferencia eleccion, Cui ciudadano) {
        if (participaciones.existe(eleccion.id(), ciudadano))
            throw new AlreadyVotedException();
    }

    public Votante validarEmpadronado(
            EleccionReferencia eleccion,
            Cui ciudadano) {

        return padron.buscar(eleccion.id(), ciudadano)
                .orElseThrow(NotRegisteredToVoteException::new);
    }
}
