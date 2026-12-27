package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.usecases.cambiarestado.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.usecases.cambiarestado.application.CambiarEstadoCommand;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.usecases.cambiarestado.application.CambiarEstadoResult;
import com.luisbaquiax.adminelectoralservice.modules.shared.HoraGuatemala;

/** Traduce entre el contrato HTTP y el del caso de uso. */
final class CambiarEstadoHttpMapper {

    private CambiarEstadoHttpMapper() {
    }

    static CambiarEstadoCommand aCommand(String codigo, CambiarEstadoRequest request) {
        return new CambiarEstadoCommand(codigo, request.estado());
    }

    static CambiarEstadoResponse aResponse(CambiarEstadoResult result) {
        return new CambiarEstadoResponse(
                result.codigo(),
                result.nombre(),
                result.estado(),
                new CambiarEstadoResponse.Calendario(
                        HoraGuatemala.desde(result.limitePartidos()),
                        HoraGuatemala.desde(result.limiteCandidaturas()),
                        HoraGuatemala.desde(result.limiteEmpadronamiento()),
                        HoraGuatemala.desde(result.inicioJornada()),
                        HoraGuatemala.desde(result.cierreJornada())),
                result.version());
    }
}
