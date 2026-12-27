package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.usecases.listar.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.usecases.listar.application.ListarEleccionesResult;
import com.luisbaquiax.adminelectoralservice.modules.shared.HoraGuatemala;

/** Traduce entre el contrato HTTP y el del caso de uso. */
final class ListarEleccionesHttpMapper {

    private ListarEleccionesHttpMapper() {
    }

    static ListarEleccionesResponse aResponse(ListarEleccionesResult result) {
        return new ListarEleccionesResponse(
                result.codigo(),
                result.nombre(),
                result.estado(),
                new ListarEleccionesResponse.Calendario(
                        HoraGuatemala.desde(result.limitePartidos()),
                        HoraGuatemala.desde(result.limiteCandidaturas()),
                        HoraGuatemala.desde(result.limiteEmpadronamiento()),
                        HoraGuatemala.desde(result.inicioJornada()),
                        HoraGuatemala.desde(result.cierreJornada())),
                result.version());
    }
}
