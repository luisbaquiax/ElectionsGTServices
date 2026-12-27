package com.luisbaquiax.votingservice.modules.voting.usecases.consultarpapeleta.application;

import com.luisbaquiax.votingservice.modules.voting.domain.models.CandidaturaReferencia;

import java.util.List;

/** Opciones del ciudadano. Saber que ya votó no revela qué eligió. */
public record ConsultarPapeletaResult(
        String eleccion,
        String municipio,
        boolean yaVoto,
        List<CandidaturaReferencia> candidaturas) {
}
