package com.luisbaquiax.votingservice.modules.voting.usecases.publicarresultados.http;

import com.luisbaquiax.votingservice.modules.shared.HoraGuatemala;
import com.luisbaquiax.votingservice.modules.voting.domain.models.EstadoPublicacion;
import com.luisbaquiax.votingservice.modules.voting.usecases.publicarresultados.application.PublicarResultadosCommand;
import com.luisbaquiax.votingservice.modules.voting.usecases.publicarresultados.application.PublicarResultadosResult;

final class PublicarResultadosHttpMapper {

    private PublicarResultadosHttpMapper() {
    }

    static PublicarResultadosCommand aCommand(String codigo, PublicarResultadosRequest request) {
        return new PublicarResultadosCommand(codigo, EstadoPublicacion.valueOf(request.estado()));
    }

    static PublicarResultadosResponse aResponse(PublicarResultadosResult result) {
        return new PublicarResultadosResponse(
                result.eleccion(),
                result.estado(),
                HoraGuatemala.desde(result.publicadoEn()));
    }
}
