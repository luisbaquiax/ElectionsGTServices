package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.validators;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.models.Eleccion;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Clock;

/** La elección está en configuración y dentro del plazo de candidaturas. */
@Component
@RequiredArgsConstructor
public class ReglaPlazoCandidaturas {

    private final Clock reloj;

    public void validar(Eleccion eleccion) {
        eleccion.exigirInscripcionCandidaturas(reloj.instant());
    }
}
