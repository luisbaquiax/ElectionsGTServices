package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.validators;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.Cargo;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.exceptions.MunicipalityMismatchException;
import org.springframework.stereotype.Component;

/** Una alcaldía lleva municipio; la presidencia, no. */
@Component
public class ReglaMunicipioSegunCargo {

    public void validar(Cargo cargo, String municipio) {
        boolean requerido = cargo == Cargo.ALCALDIA;
        if (requerido != (municipio != null))
            throw new MunicipalityMismatchException(requerido
                    ? "Debe indicar el municipio de la alcaldía."
                    : "La candidatura a presidencia no lleva municipio.");
    }
}
