package com.luisbaquiax.votingservice.modules.voting.domain.models;

/**
 * Votos de una opción sumados en un municipio.
 *
 * @param candidaturaId nulo es voto en blanco
 */
public record VotosMunicipio(Cargo cargo, String municipio, Long candidaturaId, long votos) {
}
