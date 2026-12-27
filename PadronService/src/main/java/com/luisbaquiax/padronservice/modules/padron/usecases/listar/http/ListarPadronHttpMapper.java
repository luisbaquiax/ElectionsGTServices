package com.luisbaquiax.padronservice.modules.padron.usecases.listar.http;

import com.luisbaquiax.padronservice.modules.padron.usecases.listar.application.ListarPadronQuery;
import com.luisbaquiax.padronservice.modules.padron.usecases.listar.application.ListarPadronResult;
import com.luisbaquiax.padronservice.modules.shared.HoraGuatemala;
import com.luisbaquiax.padronservice.modules.shared.application.api.pagination.SolicitudPagina;

/** Traduce entre el contrato HTTP y el del caso de uso. */
final class ListarPadronHttpMapper {

    private ListarPadronHttpMapper() {
    }

    static ListarPadronQuery aQuery(
            String eleccion,
            ListarPadronRequest request,
            SolicitudPagina pagina) {

        return new ListarPadronQuery(
                eleccion,
                request.departamento(),
                request.municipio(),
                request.centro(),
                request.mesa(),
                pagina);
    }

    static ListarPadronResponse aResponse(ListarPadronResult result) {
        return new ListarPadronResponse(
                result.cui(),
                result.departamento(),
                result.municipio(),
                result.centro(),
                result.mesa(),
                HoraGuatemala.desde(result.registradoEn()));
    }
}
