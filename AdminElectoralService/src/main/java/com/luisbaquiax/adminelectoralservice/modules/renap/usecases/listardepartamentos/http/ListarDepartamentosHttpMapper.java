package com.luisbaquiax.adminelectoralservice.modules.renap.usecases.listardepartamentos.http;

import com.luisbaquiax.adminelectoralservice.modules.renap.usecases.listardepartamentos.application.ListarDepartamentosResult;

final class ListarDepartamentosHttpMapper {

    private ListarDepartamentosHttpMapper() {
    }

    static ListarDepartamentosResponse aResponse(ListarDepartamentosResult departamento) {
        return new ListarDepartamentosResponse(
                departamento.codigo(),
                departamento.nombre());
    }
}
