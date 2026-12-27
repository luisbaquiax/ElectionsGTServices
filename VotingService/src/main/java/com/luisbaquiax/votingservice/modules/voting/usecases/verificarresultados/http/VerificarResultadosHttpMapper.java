package com.luisbaquiax.votingservice.modules.voting.usecases.verificarresultados.http;

import com.luisbaquiax.votingservice.modules.shared.application.api.pagination.SolicitudPagina;
import com.luisbaquiax.votingservice.modules.voting.domain.models.TotalAmbito;
import com.luisbaquiax.votingservice.modules.voting.usecases.verificarresultados.application.VerificarResultadosQuery;
import com.luisbaquiax.votingservice.modules.voting.usecases.verificarresultados.application.VerificarResultadosResult;
import com.luisbaquiax.votingservice.modules.voting.usecases.verificarresultados.http.VerificarResultadosResponse.TotalResponse;

final class VerificarResultadosHttpMapper {

    private VerificarResultadosHttpMapper() {
    }

    static VerificarResultadosQuery aQuery(String codigo, SolicitudPagina solicitud) {
        return new VerificarResultadosQuery(codigo, solicitud);
    }

    static VerificarResultadosResponse aResponse(VerificarResultadosResult verificacion) {
        return new VerificarResultadosResponse(
                verificacion.estado(),
                verificacion.participaciones(),
                verificacion.papeletas(),
                verificacion.coincide(),
                verificacion.ambitos().convertir(VerificarResultadosHttpMapper::total));
    }

    private static TotalResponse total(TotalAmbito total) {
        return new TotalResponse(
                total.cargo(),
                total.nivel(),
                total.departamento(),
                total.municipio(),
                total.papeletas(),
                total.votos(),
                total.coincide());
    }
}
