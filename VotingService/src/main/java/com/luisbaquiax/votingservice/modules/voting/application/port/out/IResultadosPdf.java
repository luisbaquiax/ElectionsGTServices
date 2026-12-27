package com.luisbaquiax.votingservice.modules.voting.application.port.out;

import com.luisbaquiax.votingservice.modules.voting.application.readmodel.ResultadosPublicados;

import java.util.Map;

public interface IResultadosPdf {

    /** @param territorios nombre por código; si falta uno, se muestra el código */
    byte[] generar(ResultadosPublicados resultados, Map<String, String> territorios);
}
