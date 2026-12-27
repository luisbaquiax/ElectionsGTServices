package com.luisbaquiax.votingservice.modules.voting.usecases.exportarresultados.application;

import com.luisbaquiax.votingservice.modules.voting.application.port.out.IMunicipioRepository;
import com.luisbaquiax.votingservice.modules.voting.application.port.out.IResultadosPdf;
import com.luisbaquiax.votingservice.modules.voting.application.readmodel.ResultadosPublicados;
import com.luisbaquiax.votingservice.modules.voting.usecases.helpers.LectorResultados;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Genera el PDF. Se entrega por la misma ruta que la consulta, según la cabecera Accept: su
 * endpoint es {@code ConsultarResultadosEndpoint}.
 */
@Service
@RequiredArgsConstructor
public class ExportarResultadosUseCase {

    private final LectorResultados lector;
    private final IMunicipioRepository municipios;
    private final IResultadosPdf pdf;

    /** Los nombres de los territorios son locales: no consulta RENAP ni a otro servicio. */
    @Transactional(readOnly = true)
    public ExportarResultadosResult ejecutar(ExportarResultadosQuery query) {
        ResultadosPublicados resultados = lector.definitivos(query.eleccion(), query.filtro());
        return new ExportarResultadosResult(pdf.generar(
                resultados,
                municipios.nombrar(resultados.eleccion().id())));
    }
}
