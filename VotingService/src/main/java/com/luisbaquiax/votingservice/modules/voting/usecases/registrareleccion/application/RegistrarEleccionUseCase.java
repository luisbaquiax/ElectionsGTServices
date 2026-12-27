package com.luisbaquiax.votingservice.modules.voting.usecases.registrareleccion.application;

import com.luisbaquiax.votingservice.modules.voting.application.port.out.ICandidaturaRepository;
import com.luisbaquiax.votingservice.modules.voting.application.port.out.IEleccionRepository;
import com.luisbaquiax.votingservice.modules.voting.application.port.out.IMunicipioRepository;
import com.luisbaquiax.votingservice.modules.voting.domain.models.EleccionReferencia;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/** Guarda la elección programada, su papeleta congelada y sus municipios. */
@Service
@RequiredArgsConstructor
public class RegistrarEleccionUseCase {

    private final IEleccionRepository elecciones;
    private final ICandidaturaRepository candidaturas;
    private final IMunicipioRepository municipios;

    /** MANDATORY: corre en la transacción del consumidor, junto con {@code processed_event}. */
    @Transactional(propagation = Propagation.MANDATORY)
    public void ejecutar(RegistrarEleccionCommand command) {
        elecciones.registrar(EleccionReferencia.programada(
                command.eleccionId(),
                command.codigo(),
                command.nombre(),
                command.inicioJornada(),
                command.cierreJornada()));
        candidaturas.registrar(command.eleccionId(), command.candidaturas());
        municipios.registrar(command.eleccionId(), command.municipios());
    }
}
