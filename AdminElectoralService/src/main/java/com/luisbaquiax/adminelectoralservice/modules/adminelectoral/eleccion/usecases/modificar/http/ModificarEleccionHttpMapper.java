package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.usecases.modificar.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.usecases.modificar.application.ModificarEleccionCommand;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.usecases.modificar.application.ModificarEleccionResult;
import com.luisbaquiax.adminelectoralservice.modules.shared.HoraGuatemala;

/** Traduce entre el contrato HTTP y el del caso de uso. */
final class ModificarEleccionHttpMapper {

    private ModificarEleccionHttpMapper() {
    }

    static ModificarEleccionCommand aCommand(String codigo, ModificarEleccionRequest request) {
        return new ModificarEleccionCommand(
                codigo,
                request.nombre(),
                HoraGuatemala.aInstante(request.calendario().limitePartidos()),
                HoraGuatemala.aInstante(request.calendario().limiteCandidaturas()),
                HoraGuatemala.aInstante(request.calendario().limiteEmpadronamiento()),
                HoraGuatemala.aInstante(request.calendario().inicioJornada()),
                HoraGuatemala.aInstante(request.calendario().cierreJornada()),
                request.version());
    }

    static ModificarEleccionResponse aResponse(ModificarEleccionResult result) {
        return new ModificarEleccionResponse(
                result.codigo(),
                result.nombre(),
                result.estado(),
                new ModificarEleccionResponse.Calendario(
                        HoraGuatemala.desde(result.limitePartidos()),
                        HoraGuatemala.desde(result.limiteCandidaturas()),
                        HoraGuatemala.desde(result.limiteEmpadronamiento()),
                        HoraGuatemala.desde(result.inicioJornada()),
                        HoraGuatemala.desde(result.cierreJornada())),
                result.version());
    }
}
