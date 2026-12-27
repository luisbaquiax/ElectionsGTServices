package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.centro.listar.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.centro.listar.application.ListarCentrosResult;

/** Traduce entre el contrato HTTP y el del caso de uso. */
final class ListarCentrosHttpMapper {

    private ListarCentrosHttpMapper() {
    }

    static ListarCentrosResponse aResponse(ListarCentrosResult result) {
        return new ListarCentrosResponse(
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
