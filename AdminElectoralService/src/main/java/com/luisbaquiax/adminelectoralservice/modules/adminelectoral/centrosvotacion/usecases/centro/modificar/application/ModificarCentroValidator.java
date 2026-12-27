package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.centro.modificar.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Territorio;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Centro;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.centro.validators.ReglaMunicipioConCandidaturas;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.centro.validators.ReglaMunicipioExistente;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Reglas de la modificación de un centro. */
@Component
@RequiredArgsConstructor
public class ModificarCentroValidator {

    private final ReglaMunicipioExistente municipioExistente;
    private final ReglaMunicipioConCandidaturas municipioConCandidaturas;

    /** Consulta RENAP: se llama antes de abrir la transacción. */
    public Territorio validarMunicipio(ModificarCentroCommand command) {
        return municipioExistente.validar(command.departamento(), command.municipio());
    }

    /** Si el centro cambia de municipio, el anterior no puede quedarse sin centros. */
    public void validarCambio(Centro actual, ModificarCentroCommand command) {
        if (!actual.municipio().equals(command.municipio()))
            municipioConCandidaturas.validarRetiro(actual);
    }
}
