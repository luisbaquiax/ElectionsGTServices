package com.luisbaquiax.votingservice.modules.voting.usecases.verificarresultados.http;

import com.luisbaquiax.votingservice.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Cargo;
import com.luisbaquiax.votingservice.modules.voting.domain.models.EstadoPublicacion;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Nivel;

record VerificarResultadosResponse(
        EstadoPublicacion estado,
        long participaciones,
        long papeletas,
        boolean coincide,
        Pagina<TotalResponse> ambitos) {

    record TotalResponse(
            Cargo cargo,
            Nivel nivel,
            String departamento,
            String municipio,
            long papeletas,
            long votos,
            boolean coincide) {
    }
}
