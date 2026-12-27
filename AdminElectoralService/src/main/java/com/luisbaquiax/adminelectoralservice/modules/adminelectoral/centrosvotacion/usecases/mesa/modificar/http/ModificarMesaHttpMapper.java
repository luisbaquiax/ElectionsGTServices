package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.mesa.modificar.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.mesa.modificar.application.ModificarMesaCommand;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.mesa.modificar.application.ModificarMesaResult;

/** Traduce entre el contrato HTTP y el del caso de uso. */
final class ModificarMesaHttpMapper {

    private ModificarMesaHttpMapper() {
    }

    static ModificarMesaCommand aCommand(
            String eleccion,
            String centro,
            String mesa,
            ModificarMesaRequest request) {
        return new ModificarMesaCommand(eleccion, centro, mesa, request.capacidad());
    }

    static ModificarMesaResponse aResponse(ModificarMesaResult result) {
        return new ModificarMesaResponse(
                result.codigo(),
                result.capacidad(),
                result.ocupados(),
                result.disponibles());
    }
}
