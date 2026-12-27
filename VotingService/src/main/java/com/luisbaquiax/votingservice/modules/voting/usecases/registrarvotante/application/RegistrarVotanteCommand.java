package com.luisbaquiax.votingservice.modules.voting.usecases.registrarvotante.application;

import com.luisbaquiax.votingservice.modules.shared.Cui;

public record RegistrarVotanteCommand(
        long eleccionId,
        Cui ciudadano,
        String municipio,
        long mesaId) {
}
