package com.luisbaquiax.padronservice.modules.padron.usecases.listar.application;

import com.luisbaquiax.padronservice.modules.shared.application.api.pagination.SolicitudPagina;

/** Los códigos nulos no filtran. */
public record ListarPadronQuery(
        String eleccion,
        String departamento,
        String municipio,
        String centro,
        String mesa,
        SolicitudPagina pagina) {
}
