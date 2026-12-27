package com.luisbaquiax.votingservice.modules.voting.usecases.consultarresultados.application;

import com.luisbaquiax.votingservice.modules.shared.application.api.pagination.SolicitudPagina;
import com.luisbaquiax.votingservice.modules.voting.application.port.out.FiltroResultados;

/** Los valores nulos del filtro no filtran. */
public record ConsultarResultadosQuery(
        String eleccion,
        FiltroResultados filtro,
        SolicitudPagina pagina) {
}
