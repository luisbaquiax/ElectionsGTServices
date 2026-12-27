package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.validators;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.port.out.ICandidaturaRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.exceptions.CandidateAlreadyRegisteredException;
import com.luisbaquiax.adminelectoralservice.modules.shared.Cui;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Un ciudadano tiene una sola candidatura activa por elección.
 * Da un error claro antes de escribir; el índice único es la garantía.
 */
@Component
@RequiredArgsConstructor
public class ReglaCandidatoUnico {

    private final ICandidaturaRepository candidaturas;

    /** @param propiaId candidatura que se corrige, o nulo si es nueva */
    public void validar(long eleccionId, Long propiaId, Cui candidato) {
        candidaturas.buscarActivaDe(eleccionId, candidato)
                .filter(otra -> !otra.id().equals(propiaId))
                .ifPresent(otra -> {
                    throw new CandidateAlreadyRegisteredException();
                });
    }
}
