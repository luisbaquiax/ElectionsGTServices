package com.luisbaquiax.votingservice.modules.voting.usecases.publicarresultados.http;

import com.luisbaquiax.votingservice.modules.voting.domain.models.EstadoPublicacion;

import java.time.OffsetDateTime;

record PublicarResultadosResponse(
        String eleccion,
        EstadoPublicacion estado,
        OffsetDateTime publicadoEn) {
}
