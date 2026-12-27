package com.luisbaquiax.votingservice.modules.voting.domain.models;

import com.luisbaquiax.votingservice.modules.voting.domain.exceptions.PublicationNotAllowedException;

import java.time.Instant;

/** Publicación de los resultados de una elección. Las fechas son nulas hasta que ocurren. */
public record Publicacion(
        long eleccionId,
        EstadoPublicacion estado,
        Instant escrutadaEn,
        Instant preliminarEn,
        Instant definitivaEn) {

    public static Publicacion escrutada(long eleccionId, Instant ahora) {
        return new Publicacion(eleccionId, EstadoPublicacion.SIN_PUBLICAR, ahora, null, null);
    }

    /** Solo avanza un paso: primero PRELIMINAR y después DEFINITIVO. */
    public Publicacion publicar(EstadoPublicacion destino, Instant ahora) {
        if (destino.ordinal() != estado.ordinal() + 1)
            throw new PublicationNotAllowedException(destino, estado);
        return destino == EstadoPublicacion.PRELIMINAR
                ? new Publicacion(eleccionId, destino, escrutadaEn, ahora, null)
                : new Publicacion(eleccionId, destino, escrutadaEn, preliminarEn, ahora);
    }
}
