package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.listaraprobados.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.listaraprobados.application.ListarPartidosAprobadosResult;

/** Traduce entre el contrato HTTP y el del caso de uso. */
final class ListarPartidosAprobadosHttpMapper {

    private ListarPartidosAprobadosHttpMapper() {
    }

    /** El logotipo de un partido aprobado es público. */
    static ListarPartidosAprobadosResponse aResponse(ListarPartidosAprobadosResult result) {
        return new ListarPartidosAprobadosResponse(
                result.id(),
                result.nombre(),
                result.siglas(),
                "/api/v1/archivos/" + result.logotipoId());
    }
}
