package com.luisbaquiax.votingservice.modules.voting.usecases.consultarpapeleta.http;

import com.luisbaquiax.votingservice.modules.shared.Cui;
import com.luisbaquiax.votingservice.modules.voting.domain.models.CandidaturaReferencia;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Cargo;
import com.luisbaquiax.votingservice.modules.voting.usecases.consultarpapeleta.application.ConsultarPapeletaQuery;
import com.luisbaquiax.votingservice.modules.voting.usecases.consultarpapeleta.application.ConsultarPapeletaResult;
import com.luisbaquiax.votingservice.modules.voting.usecases.consultarpapeleta.http.ConsultarPapeletaResponse.Opcion;

import java.util.List;

final class ConsultarPapeletaHttpMapper {

    private ConsultarPapeletaHttpMapper() {
    }

    static ConsultarPapeletaQuery aQuery(String codigo, Cui ciudadano) {
        return new ConsultarPapeletaQuery(codigo, ciudadano);
    }

    static ConsultarPapeletaResponse aResponse(ConsultarPapeletaResult papeleta) {
        return new ConsultarPapeletaResponse(
                papeleta.eleccion(),
                papeleta.municipio(),
                papeleta.yaVoto(),
                opciones(papeleta, Cargo.PRESIDENCIA),
                opciones(papeleta, Cargo.ALCALDIA));
    }

    private static List<Opcion> opciones(ConsultarPapeletaResult papeleta, Cargo cargo) {
        return papeleta.candidaturas().stream()
                .filter(candidatura -> candidatura.cargo() == cargo)
                .map(ConsultarPapeletaHttpMapper::opcion)
                .toList();
    }

    private static Opcion opcion(CandidaturaReferencia candidatura) {
        return new Opcion(
                candidatura.id(),
                candidatura.nombre(),
                candidatura.partido(),
                candidatura.siglas(),
                candidatura.fotografiaId());
    }
}
