package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.centro.crear.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.centro.crear.application.CrearCentroCommand;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.centro.crear.application.CrearCentroResult;

/** Traduce entre el contrato HTTP y el del caso de uso. */
final class CrearCentroHttpMapper {

    private CrearCentroHttpMapper() {
    }

    static CrearCentroCommand aCommand(String eleccion, CrearCentroRequest request) {
        return new CrearCentroCommand(
                eleccion,
                request.codigo(),
                request.nombre(),
                request.direccion(),
                request.departamento(),
                request.municipio());
    }

    static CrearCentroResponse aResponse(CrearCentroResult result) {
        return new CrearCentroResponse(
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
