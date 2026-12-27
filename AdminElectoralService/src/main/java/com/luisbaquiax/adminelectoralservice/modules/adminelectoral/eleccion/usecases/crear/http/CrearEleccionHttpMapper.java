package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.usecases.crear.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.usecases.crear.application.CrearEleccionCommand;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.usecases.crear.application.CrearEleccionResult;
import com.luisbaquiax.adminelectoralservice.modules.shared.HoraGuatemala;

/** Traduce entre el contrato HTTP y el del caso de uso. */
final class CrearEleccionHttpMapper {

    private CrearEleccionHttpMapper() {
    }

    static CrearEleccionCommand aCommand(CrearEleccionRequest request) {
        return new CrearEleccionCommand(
                request.codigo(),
                request.nombre(),
                HoraGuatemala.aInstante(request.calendario().limitePartidos()),
                HoraGuatemala.aInstante(request.calendario().limiteCandidaturas()),
                HoraGuatemala.aInstante(request.calendario().limiteEmpadronamiento()),
                HoraGuatemala.aInstante(request.calendario().inicioJornada()),
                HoraGuatemala.aInstante(request.calendario().cierreJornada()));
    }

    static CrearEleccionResponse aResponse(CrearEleccionResult result) {
        return new CrearEleccionResponse(
                result.codigo(),
                result.nombre(),
                result.estado(),
                new CrearEleccionResponse.Calendario(
                        HoraGuatemala.desde(result.limitePartidos()),
                        HoraGuatemala.desde(result.limiteCandidaturas()),
                        HoraGuatemala.desde(result.limiteEmpadronamiento()),
                        HoraGuatemala.desde(result.inicioJornada()),
                        HoraGuatemala.desde(result.cierreJornada())),
                result.version());
    }
}
