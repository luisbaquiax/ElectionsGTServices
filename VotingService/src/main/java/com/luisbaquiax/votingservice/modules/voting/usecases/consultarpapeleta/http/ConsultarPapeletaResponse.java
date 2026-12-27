package com.luisbaquiax.votingservice.modules.voting.usecases.consultarpapeleta.http;

import java.util.List;

/** El voto en blanco también es una opción en ambos cargos. */
record ConsultarPapeletaResponse(
        String eleccion,
        String municipio,
        boolean yaVoto,
        List<Opcion> presidencia,
        List<Opcion> alcaldia) {

    record Opcion(
            long candidaturaId,
            String nombre,
            String partido,
            String siglas,
            long fotografiaId) {
    }
}
