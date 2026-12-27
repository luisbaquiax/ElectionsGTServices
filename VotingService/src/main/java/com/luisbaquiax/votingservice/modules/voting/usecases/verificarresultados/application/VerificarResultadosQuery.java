package com.luisbaquiax.votingservice.modules.voting.usecases.verificarresultados.application;

import com.luisbaquiax.votingservice.modules.shared.application.api.pagination.SolicitudPagina;

public record VerificarResultadosQuery(String eleccion, SolicitudPagina pagina) {
}
