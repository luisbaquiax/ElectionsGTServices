package com.luisbaquiax.votingservice.modules.voting.usecases.consultarpapeleta.application;

import com.luisbaquiax.votingservice.modules.shared.Cui;

public record ConsultarPapeletaQuery(String eleccion, Cui ciudadano) {
}
