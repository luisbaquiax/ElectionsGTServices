package com.luisbaquiax.votingservice.modules.voting.usecases.helpers;

import com.luisbaquiax.votingservice.modules.voting.application.port.out.FiltroResultados;
import com.luisbaquiax.votingservice.modules.voting.application.port.out.ICandidaturaRepository;
import com.luisbaquiax.votingservice.modules.voting.application.port.out.IResultadoRepository;
import com.luisbaquiax.votingservice.modules.voting.application.readmodel.ResultadosPublicados;
import com.luisbaquiax.votingservice.modules.voting.domain.exceptions.PdfNotAvailableException;
import com.luisbaquiax.votingservice.modules.voting.domain.exceptions.ResultsNotPublishedException;
import com.luisbaquiax.votingservice.modules.voting.domain.models.CandidaturaReferencia;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Conteo;
import com.luisbaquiax.votingservice.modules.voting.domain.models.EleccionReferencia;
import com.luisbaquiax.votingservice.modules.voting.domain.models.EstadoPublicacion;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Publicacion;
import com.luisbaquiax.votingservice.modules.voting.domain.models.ResultadoAmbito.VotosCandidatura;
import com.luisbaquiax.votingservice.modules.voting.domain.models.ResultadoAmbito;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Lee los resultados publicados; lo comparten la consulta y la exportación a PDF. */
@Component
@RequiredArgsConstructor
public class LectorResultados {

    private final BuscadorEleccion elecciones;
    private final ICandidaturaRepository candidaturas;
    private final IResultadoRepository resultados;

    /** Preliminares o definitivos. */
    @Transactional(readOnly = true)
    public ResultadosPublicados publicados(String codigoEleccion, FiltroResultados filtro) {
        EleccionReferencia eleccion = elecciones.buscar(codigoEleccion);
        Publicacion publicacion = resultados.buscar(eleccion.id())
                .filter(actual -> actual.estado() != EstadoPublicacion.SIN_PUBLICAR)
                .orElseThrow(ResultsNotPublishedException::new);
        return new ResultadosPublicados(
                eleccion,
                publicacion,
                agrupar(
                        resultados.listar(eleccion.id(), filtro),
                        candidaturas.listarAprobadas(eleccion.id())));
    }

    /** Solo los definitivos se exportan. */
    @Transactional(readOnly = true)
    public ResultadosPublicados definitivos(String codigoEleccion, FiltroResultados filtro) {
        ResultadosPublicados publicados = publicados(codigoEleccion, filtro);
        if (publicados.publicacion().estado() != EstadoPublicacion.DEFINITIVO)
            throw new PdfNotAvailableException();
        return publicados;
    }

    private static List<ResultadoAmbito> agrupar(
            List<Conteo> conteos,
            List<CandidaturaReferencia> aprobadas) {

        Map<Long, CandidaturaReferencia> porId = aprobadas.stream()
                .collect(Collectors.toMap(CandidaturaReferencia::id, Function.identity()));
        Map<List<Object>, List<Conteo>> ambitos = new LinkedHashMap<>();
        for (Conteo conteo : conteos)
            ambitos.computeIfAbsent(clave(conteo), clave -> new ArrayList<>()).add(conteo);
        return ambitos.values().stream()
                .map(filas -> resumir(filas, porId))
                .toList();
    }

    /** Los territorios que no aplican quedan vacíos, porque una lista inmutable no los admite. */
    private static List<Object> clave(Conteo conteo) {
        return List.of(
                conteo.cargo(),
                conteo.nivel(),
                conteo.departamento() == null ? "" : conteo.departamento(),
                conteo.municipio() == null ? "" : conteo.municipio());
    }

    private static ResultadoAmbito resumir(
            List<Conteo> filas,
            Map<Long, CandidaturaReferencia> porId) {

        Conteo ambito = filas.getFirst();
        return new ResultadoAmbito(
                ambito.cargo(),
                ambito.nivel(),
                ambito.departamento(),
                ambito.municipio(),
                filas.stream()
                        .filter(fila -> fila.candidaturaId() != null)
                        .map(fila -> new VotosCandidatura(
                                porId.get(fila.candidaturaId()),
                                fila.votos()))
                        .toList(),
                filas.stream()
                        .filter(fila -> fila.candidaturaId() == null)
                        .mapToLong(Conteo::votos)
                        .sum());
    }
}
