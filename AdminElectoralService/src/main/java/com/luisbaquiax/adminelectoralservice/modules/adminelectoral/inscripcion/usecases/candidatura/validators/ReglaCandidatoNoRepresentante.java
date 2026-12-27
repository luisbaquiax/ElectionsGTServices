package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.validators;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.exceptions.CandidateIsRepresentativeException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Partido;
import com.luisbaquiax.adminelectoralservice.modules.shared.Cui;
import org.springframework.stereotype.Component;

/** El representante no puede ser candidato de su propio partido. */
@Component
public class ReglaCandidatoNoRepresentante {

    public void validar(Partido partido, Cui candidato) {
        if (candidato.equals(partido.representante()))
            throw new CandidateIsRepresentativeException();
    }
}
