package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.validators;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.application.port.out.ICentroRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.exceptions.MunicipalityWithoutCentersException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** El municipio de una alcaldía tiene centros en la elección. */
@Component
@RequiredArgsConstructor
public class ReglaMunicipioConCentros {

    private final ICentroRepository centros;

    /** Un municipio nulo (presidencia) no se comprueba. */
    public void validar(long eleccionId, String municipio) {
        if (municipio != null && !centros.municipiosConCentros(eleccionId).contains(municipio))
            throw new MunicipalityWithoutCentersException();
    }
}
