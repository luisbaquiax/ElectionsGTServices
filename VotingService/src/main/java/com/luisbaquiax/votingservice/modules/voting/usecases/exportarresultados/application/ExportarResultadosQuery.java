package com.luisbaquiax.votingservice.modules.voting.usecases.exportarresultados.application;

import com.luisbaquiax.votingservice.modules.voting.application.port.out.FiltroResultados;

public record ExportarResultadosQuery(String eleccion, FiltroResultados filtro) {
}
