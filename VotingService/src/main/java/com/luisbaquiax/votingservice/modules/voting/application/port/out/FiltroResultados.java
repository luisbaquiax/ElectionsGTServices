package com.luisbaquiax.votingservice.modules.voting.application.port.out;

import com.luisbaquiax.votingservice.modules.voting.domain.models.Cargo;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Nivel;

/** Los valores nulos no filtran. */
public record FiltroResultados(Cargo cargo, Nivel nivel, String departamento, String municipio) {

    public static FiltroResultados todos() {
        return new FiltroResultados(null, null, null, null);
    }
}
