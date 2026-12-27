package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.mesa.listar.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.mesa.listar.application.ListarMesasResult;

/** Traduce entre el contrato HTTP y el del caso de uso. */
final class ListarMesasHttpMapper {

    private ListarMesasHttpMapper() {
    }

    static ListarMesasResponse aResponse(ListarMesasResult result) {
        return new ListarMesasResponse(
                result.codigo(),
                result.capacidad(),
                result.ocupados(),
                result.disponibles());
    }
}
