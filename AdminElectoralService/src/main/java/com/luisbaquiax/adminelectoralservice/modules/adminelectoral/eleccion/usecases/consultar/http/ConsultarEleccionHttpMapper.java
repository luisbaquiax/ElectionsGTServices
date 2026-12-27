package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.usecases.consultar.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.usecases.consultar.application.ConsultarEleccionResult;
import com.luisbaquiax.adminelectoralservice.modules.shared.HoraGuatemala;

/** Traduce entre el contrato HTTP y el del caso de uso. */
final class ConsultarEleccionHttpMapper {

    private ConsultarEleccionHttpMapper() {
    }

    static ConsultarEleccionResponse aResponse(ConsultarEleccionResult result) {
        return new ConsultarEleccionResponse(
                result.codigo(),
                result.nombre(),
                result.estado(),
                new ConsultarEleccionResponse.Calendario(
                        HoraGuatemala.desde(result.limitePartidos()),
                        HoraGuatemala.desde(result.limiteCandidaturas()),
                        HoraGuatemala.desde(result.limiteEmpadronamiento()),
                        HoraGuatemala.desde(result.inicioJornada()),
                        HoraGuatemala.desde(result.cierreJornada())),
                result.version());
    }
}
