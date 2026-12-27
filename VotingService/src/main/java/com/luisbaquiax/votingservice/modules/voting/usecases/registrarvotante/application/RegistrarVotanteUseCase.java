package com.luisbaquiax.votingservice.modules.voting.usecases.registrarvotante.application;

import com.luisbaquiax.votingservice.modules.voting.application.port.out.IPadronRepository;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Votante;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/** Agrega a un ciudadano a la copia local del padrón. */
@Service
@RequiredArgsConstructor
public class RegistrarVotanteUseCase {

    private final IPadronRepository padron;

    /** MANDATORY: corre en la transacción del consumidor, junto con {@code processed_event}. */
    @Transactional(propagation = Propagation.MANDATORY)
    public void ejecutar(RegistrarVotanteCommand command) {
        padron.registrar(
                command.eleccionId(),
                new Votante(command.ciudadano(), command.municipio(), command.mesaId()));
    }
}
