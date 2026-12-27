package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.centro.crear.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Territorio;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.centro.validators.ReglaMunicipioExistente;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** El municipio se valida en RENAP; el estado de la elección, dentro de la transacción. */
@Component
@RequiredArgsConstructor
public class CrearCentroValidator {

    private final ReglaMunicipioExistente municipioExistente;

    /** @return la ubicación con los nombres de RENAP */
    public Territorio validar(CrearCentroCommand command) {
        return municipioExistente.validar(command.departamento(), command.municipio());
    }
}
