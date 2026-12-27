package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.mesa.crear.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.mesa.crear.application.CrearMesaCommand;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.mesa.crear.application.CrearMesaResult;

/** Traduce entre el contrato HTTP y el del caso de uso. */
final class CrearMesaHttpMapper {

    private CrearMesaHttpMapper() {
    }

    static CrearMesaCommand aCommand(String eleccion, String centro, CrearMesaRequest request) {
        return new CrearMesaCommand(eleccion, centro, request.codigo(), request.capacidad());
    }

    static CrearMesaResponse aResponse(CrearMesaResult result) {
        return new CrearMesaResponse(
                result.codigo(),
                result.capacidad(),
                result.ocupados(),
                result.disponibles());
    }
}
