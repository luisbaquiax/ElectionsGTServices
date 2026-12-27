package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.centro.modificar.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.centro.modificar.application.ModificarCentroCommand;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.centro.modificar.application.ModificarCentroResult;

/** Traduce entre el contrato HTTP y el del caso de uso. */
final class ModificarCentroHttpMapper {

    private ModificarCentroHttpMapper() {
    }

    static ModificarCentroCommand aCommand(
            String eleccion,
            String centro,
            ModificarCentroRequest request) {
        return new ModificarCentroCommand(
                eleccion,
                centro,
                request.nombre(),
                request.direccion(),
                request.departamento(),
                request.municipio());
    }

    static ModificarCentroResponse aResponse(ModificarCentroResult result) {
        return new ModificarCentroResponse(
                result.codigo(),
                result.nombre(),
                result.direccion(),
                result.departamento(),
                result.municipio(),
                result.mesas(),
                result.capacidad(),
                result.ocupados());
    }
}
