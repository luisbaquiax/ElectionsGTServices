package com.luisbaquiax.votingservice.modules.voting.application.port.out;

import com.luisbaquiax.votingservice.modules.voting.domain.models.CandidaturaReferencia;

import java.util.List;

/** Papeleta congelada al programar la elección. */
public interface ICandidaturaRepository {

    /** Las de presidencia, seguidas de las de alcaldía del municipio. */
    List<CandidaturaReferencia> listarPapeleta(long eleccionId, String municipio);

    /** Todas las de la elección, de ambos cargos. */
    List<CandidaturaReferencia> listarAprobadas(long eleccionId);

    /** Omite las que ya existen. */
    void registrar(long eleccionId, List<CandidaturaReferencia> candidaturas);
}
