package com.luisbaquiax.votingservice.modules.voting.domain.models;

/**
 * Votos de una opción en un ámbito.
 *
 * @param candidaturaId nulo es voto en blanco
 */
public record Conteo(
        Cargo cargo,
        Nivel nivel,
        String departamento,
        String municipio,
        Long candidaturaId,
        long votos) {
}
