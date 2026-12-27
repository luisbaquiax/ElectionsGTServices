package com.luisbaquiax.votingservice.modules.voting.domain.models;

/**
 * Candidatura aprobada, congelada al programar la elección.
 *
 * @param municipio nulo en PRESIDENCIA
 */
public record CandidaturaReferencia(
        long id,
        Cargo cargo,
        String municipio,
        String nombre,
        String partido,
        String siglas,
        long fotografiaId) {
}
