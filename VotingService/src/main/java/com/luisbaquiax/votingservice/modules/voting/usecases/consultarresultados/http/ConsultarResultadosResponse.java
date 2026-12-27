package com.luisbaquiax.votingservice.modules.voting.usecases.consultarresultados.http;

import com.luisbaquiax.votingservice.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Cargo;
import com.luisbaquiax.votingservice.modules.voting.domain.models.EstadoPublicacion;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Nivel;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

/** {@code definitivosEn} es nulo mientras los resultados son preliminares. */
record ConsultarResultadosResponse(
        String eleccion,
        String nombre,
        EstadoPublicacion estado,
        OffsetDateTime preliminaresEn,
        OffsetDateTime definitivosEn,
        Pagina<AmbitoResponse> ambitos) {

    /** Los porcentajes se calculan sobre {@code papeletas}, que incluye los votos en blanco. */
    record AmbitoResponse(
            Cargo cargo,
            Nivel nivel,
            String departamento,
            String municipio,
            long papeletas,
            List<CandidaturaResponse> candidaturas,
            long votosEnBlanco,
            BigDecimal porcentajeEnBlanco) {
    }

    record CandidaturaResponse(
            long candidaturaId,
            String nombre,
            String partido,
            String siglas,
            long votos,
            BigDecimal porcentaje) {
    }
}
