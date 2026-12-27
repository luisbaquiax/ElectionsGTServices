package com.luisbaquiax.adminelectoralservice.modules.renap.usecases.listarmunicipios.http;

import com.luisbaquiax.adminelectoralservice.modules.renap.usecases.listarmunicipios.application.ListarMunicipiosQuery;
import com.luisbaquiax.adminelectoralservice.modules.renap.usecases.listarmunicipios.application.ListarMunicipiosResult;

final class ListarMunicipiosHttpMapper {

    private ListarMunicipiosHttpMapper() {
    }

    static ListarMunicipiosQuery aQuery(String codigo) {
        return new ListarMunicipiosQuery(codigo);
    }

    static ListarMunicipiosResponse aResponse(ListarMunicipiosResult municipio) {
        return new ListarMunicipiosResponse(
                municipio.codigo(),
                municipio.nombre(),
                municipio.codigoDepartamento());
    }
}
