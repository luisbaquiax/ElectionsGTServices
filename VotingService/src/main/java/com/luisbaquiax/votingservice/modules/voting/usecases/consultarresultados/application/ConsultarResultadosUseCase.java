package com.luisbaquiax.votingservice.modules.voting.usecases.consultarresultados.application;

import com.luisbaquiax.votingservice.modules.voting.usecases.helpers.LectorResultados;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Resultados visibles para cualquier persona, preliminares o definitivos. */
@Service
@RequiredArgsConstructor
public class ConsultarResultadosUseCase {

    private final LectorResultados lector;

    @Transactional(readOnly = true)
    public ConsultarResultadosResult ejecutar(ConsultarResultadosQuery query) {
        return ConsultarResultadosResult.desde(
                lector.publicados(query.eleccion(), query.filtro()),
                query.pagina());
    }
}
