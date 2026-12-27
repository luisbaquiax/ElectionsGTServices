package com.luisbaquiax.votingservice.modules.voting.usecases.abrireleccion.application;

import com.luisbaquiax.votingservice.modules.voting.application.port.out.IEleccionRepository;
import com.luisbaquiax.votingservice.modules.voting.domain.exceptions.ElectionNotFoundException;
import com.luisbaquiax.votingservice.modules.voting.domain.models.EleccionReferencia;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/** Habilita la votación en la copia local de la elección. */
@Service
@RequiredArgsConstructor
public class AbrirEleccionUseCase {

    private final IEleccionRepository elecciones;

    /**
     * MANDATORY: corre en la transacción del consumidor, junto con {@code processed_event}. Si la
     * elección aún no llegó, falla para que el evento se reintente.
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public void ejecutar(AbrirEleccionCommand command) {
        EleccionReferencia eleccion = elecciones.bloquear(command.eleccionId())
                .orElseThrow(ElectionNotFoundException::new);
        elecciones.actualizarEstado(eleccion.abrir());
    }
}
