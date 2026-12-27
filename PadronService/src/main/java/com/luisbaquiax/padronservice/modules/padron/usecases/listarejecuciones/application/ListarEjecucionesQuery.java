package com.luisbaquiax.padronservice.modules.padron.usecases.listarejecuciones.application;

import com.luisbaquiax.padronservice.modules.shared.application.api.pagination.SolicitudPagina;

/** @param estado nulo para no filtrar */
public record ListarEjecucionesQuery(
        String eleccion,
        String estado,
        SolicitudPagina pagina) {
}
