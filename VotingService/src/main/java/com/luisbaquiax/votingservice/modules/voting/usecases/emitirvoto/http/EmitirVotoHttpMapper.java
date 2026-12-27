package com.luisbaquiax.votingservice.modules.voting.usecases.emitirvoto.http;

import com.luisbaquiax.votingservice.modules.shared.Cui;
import com.luisbaquiax.votingservice.modules.shared.HoraGuatemala;
import com.luisbaquiax.votingservice.modules.voting.usecases.emitirvoto.application.EmitirVotoCommand;
import com.luisbaquiax.votingservice.modules.voting.usecases.emitirvoto.application.EmitirVotoResult;

import java.util.List;
import java.util.Objects;

final class EmitirVotoHttpMapper {

    private EmitirVotoHttpMapper() {
    }

    static EmitirVotoCommand aCommand(String eleccion, Cui ciudadano, EmitirVotoRequest request) {
        List<EmitirVotoRequest.SeleccionRequest> enviadas = request.selecciones() == null
                ? List.of()
                : request.selecciones();
        return new EmitirVotoCommand(
                eleccion,
                ciudadano,
                enviadas.stream()
                        .filter(Objects::nonNull)
                        .map(seleccion -> new EmitirVotoCommand.Opcion(
                                seleccion.cargo(),
                                seleccion.candidaturaId(),
                                Boolean.TRUE.equals(seleccion.votoEnBlanco())))
                        .toList());
    }

    static EmitirVotoResponse aResponse(EmitirVotoResult result) {
        return new EmitirVotoResponse(result.eleccion(), HoraGuatemala.desde(result.aceptadoEn()));
    }
}
