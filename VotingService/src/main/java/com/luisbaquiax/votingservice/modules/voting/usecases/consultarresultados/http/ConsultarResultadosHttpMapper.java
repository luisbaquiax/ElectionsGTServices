package com.luisbaquiax.votingservice.modules.voting.usecases.consultarresultados.http;

import com.luisbaquiax.votingservice.modules.shared.HoraGuatemala;
import com.luisbaquiax.votingservice.modules.shared.application.api.pagination.SolicitudPagina;
import com.luisbaquiax.votingservice.modules.voting.application.port.out.FiltroResultados;
import com.luisbaquiax.votingservice.modules.voting.domain.models.CandidaturaReferencia;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Cargo;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Nivel;
import com.luisbaquiax.votingservice.modules.voting.domain.models.ResultadoAmbito;
import com.luisbaquiax.votingservice.modules.voting.usecases.consultarresultados.application.ConsultarResultadosQuery;
import com.luisbaquiax.votingservice.modules.voting.usecases.consultarresultados.application.ConsultarResultadosResult;
import com.luisbaquiax.votingservice.modules.voting.usecases.consultarresultados.http.ConsultarResultadosResponse.AmbitoResponse;
import com.luisbaquiax.votingservice.modules.voting.usecases.consultarresultados.http.ConsultarResultadosResponse.CandidaturaResponse;
import com.luisbaquiax.votingservice.modules.voting.usecases.exportarresultados.application.ExportarResultadosQuery;

import java.math.BigDecimal;

final class ConsultarResultadosHttpMapper {

    private ConsultarResultadosHttpMapper() {
    }

    static ConsultarResultadosQuery aQuery(
            String codigo,
            ConsultarResultadosRequest request,
            SolicitudPagina solicitud) {

        return new ConsultarResultadosQuery(codigo, aFiltro(request), solicitud);
    }

    static ExportarResultadosQuery aExportarQuery(
            String codigo,
            ConsultarResultadosRequest request) {

        return new ExportarResultadosQuery(codigo, aFiltro(request));
    }

    static ConsultarResultadosResponse aResponse(ConsultarResultadosResult resultados) {
        return new ConsultarResultadosResponse(
                resultados.eleccion(),
                resultados.nombre(),
                resultados.estado(),
                HoraGuatemala.desde(resultados.preliminaresEn()),
                resultados.definitivosEn() == null
                        ? null
                        : HoraGuatemala.desde(resultados.definitivosEn()),
                resultados.ambitos().convertir(ConsultarResultadosHttpMapper::ambito));
    }

    private static FiltroResultados aFiltro(ConsultarResultadosRequest request) {
        return new FiltroResultados(
                request.cargo() == null ? null : Cargo.valueOf(request.cargo()),
                request.nivel() == null ? null : Nivel.valueOf(request.nivel()),
                request.departamento(),
                request.municipio());
    }

    private static AmbitoResponse ambito(ResultadoAmbito ambito) {
        return new AmbitoResponse(
                ambito.cargo(),
                ambito.nivel(),
                ambito.departamento(),
                ambito.municipio(),
                ambito.papeletas(),
                ambito.candidaturas().stream()
                        .map(opcion -> candidatura(
                                opcion.candidatura(),
                                opcion.votos(),
                                ambito.porcentaje(opcion.votos())))
                        .toList(),
                ambito.enBlanco(),
                ambito.porcentaje(ambito.enBlanco()));
    }

    private static CandidaturaResponse candidatura(
            CandidaturaReferencia candidatura,
            long votos,
            BigDecimal porcentaje) {

        return new CandidaturaResponse(
                candidatura.id(),
                candidatura.nombre(),
                candidatura.partido(),
                candidatura.siglas(),
                votos,
                porcentaje);
    }
}
