package com.luisbaquiax.votingservice.modules.voting.application.readmodel;

import com.luisbaquiax.votingservice.modules.voting.domain.models.EleccionReferencia;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Publicacion;
import com.luisbaquiax.votingservice.modules.voting.domain.models.ResultadoAmbito;

import java.util.List;

/** Resultados con su publicación; los usan la consulta, la exportación y el PDF. */
public record ResultadosPublicados(
        EleccionReferencia eleccion,
        Publicacion publicacion,
        List<ResultadoAmbito> ambitos) {
}
