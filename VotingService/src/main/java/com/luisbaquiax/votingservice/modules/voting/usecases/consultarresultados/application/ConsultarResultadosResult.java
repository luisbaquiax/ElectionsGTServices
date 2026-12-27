package com.luisbaquiax.votingservice.modules.voting.usecases.consultarresultados.application;

import com.luisbaquiax.votingservice.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.votingservice.modules.shared.application.api.pagination.SolicitudPagina;
import com.luisbaquiax.votingservice.modules.voting.application.readmodel.ResultadosPublicados;
import com.luisbaquiax.votingservice.modules.voting.domain.models.EstadoPublicacion;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Publicacion;
import com.luisbaquiax.votingservice.modules.voting.domain.models.ResultadoAmbito;
import com.luisbaquiax.votingservice.modules.voting.usecases.helpers.Paginacion;

import java.time.Instant;

/** {@code definitivosEn} es nulo mientras los resultados son preliminares. */
public record ConsultarResultadosResult(
        String eleccion,
        String nombre,
        EstadoPublicacion estado,
        Instant preliminaresEn,
        Instant definitivosEn,
        Pagina<ResultadoAmbito> ambitos) {

    static ConsultarResultadosResult desde(
            ResultadosPublicados resultados,
            SolicitudPagina solicitud) {

        Publicacion publicacion = resultados.publicacion();
        return new ConsultarResultadosResult(
                resultados.eleccion().codigo(),
                resultados.eleccion().nombre(),
                publicacion.estado(),
                publicacion.preliminarEn(),
                publicacion.definitivaEn(),
                Paginacion.cortar(resultados.ambitos(), solicitud));
    }
}
