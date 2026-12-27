package com.luisbaquiax.votingservice.modules.voting.usecases.publicarresultados.application;

import com.luisbaquiax.votingservice.modules.voting.domain.models.EstadoPublicacion;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Publicacion;

import java.time.Instant;

public record PublicarResultadosResult(
        String eleccion,
        EstadoPublicacion estado,
        Instant publicadoEn) {

    static PublicarResultadosResult desde(String eleccion, Publicacion publicacion) {
        Instant fecha = publicacion.estado() == EstadoPublicacion.DEFINITIVO
                ? publicacion.definitivaEn()
                : publicacion.preliminarEn();
        return new PublicarResultadosResult(eleccion, publicacion.estado(), fecha);
    }
}
