package com.luisbaquiax.votingservice.modules.voting.usecases.publicarresultados.application;

import com.luisbaquiax.votingservice.modules.voting.domain.models.EstadoPublicacion;

public record PublicarResultadosCommand(String eleccion, EstadoPublicacion destino) {
}
