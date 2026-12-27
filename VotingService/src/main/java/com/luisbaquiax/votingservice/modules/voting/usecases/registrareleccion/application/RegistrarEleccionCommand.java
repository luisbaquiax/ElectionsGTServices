package com.luisbaquiax.votingservice.modules.voting.usecases.registrareleccion.application;

import com.luisbaquiax.votingservice.modules.voting.domain.models.CandidaturaReferencia;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Municipio;

import java.time.Instant;
import java.util.List;

public record RegistrarEleccionCommand(
        long eleccionId,
        String codigo,
        String nombre,
        Instant inicioJornada,
        Instant cierreJornada,
        List<CandidaturaReferencia> candidaturas,
        List<Municipio> municipios) {
}
