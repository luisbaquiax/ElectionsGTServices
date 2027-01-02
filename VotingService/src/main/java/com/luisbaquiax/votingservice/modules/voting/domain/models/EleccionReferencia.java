package com.luisbaquiax.votingservice.modules.voting.domain.models;

import com.luisbaquiax.votingservice.modules.voting.domain.exceptions.ElectionStateNotAllowedException;
import com.luisbaquiax.votingservice.modules.voting.domain.exceptions.TurnoutNotAvailableException;
import com.luisbaquiax.votingservice.modules.voting.domain.exceptions.VotingClosedException;

import java.time.Instant;

/**
 * Copia local de una elección de AdminElectoralService. Solo cambia al recibir sus eventos, y su
 * estado nunca retrocede aunque lleguen repetidos o en desorden.
 */
public record EleccionReferencia(
        long id,
        String codigo,
        String nombre,
        EstadoEleccion estado,
        Instant inicioJornada,
        Instant cierreJornada) {

    public static EleccionReferencia programada(
            long id,
            String codigo,
            String nombre,
            Instant inicioJornada,
            Instant cierreJornada) {
        return new EleccionReferencia(
                id,
                codigo,
                nombre,
                EstadoEleccion.PROGRAMADA,
                inicioJornada,
                cierreJornada);
    }

    public EleccionReferencia abrir() {
        return avanzarA(EstadoEleccion.ABIERTA);
    }

    public EleccionReferencia cerrar() {
        return avanzarA(EstadoEleccion.CERRADA);
    }

    public boolean estaCerrada() {
        return estado == EstadoEleccion.CERRADA;
    }

    /** La hora de cierre se respeta aunque EleccionCerrada todavía no haya llegado. */
    public void exigirVotacionEnCurso(Instant ahora) {
        if (estado != EstadoEleccion.ABIERTA)
            throw new ElectionStateNotAllowedException(estado);
        if (!ahora.isBefore(cierreJornada))
            throw new VotingClosedException();
    }

    /** La participación se puede consultar desde que abre la jornada. */
    public void exigirParticipacionDisponible() {
        if (estado == EstadoEleccion.PROGRAMADA)
            throw new TurnoutNotAvailableException();
    }

    private EleccionReferencia avanzarA(EstadoEleccion destino) {
        if (destino.compareTo(estado) <= 0)
            return this;
        return new EleccionReferencia(
                id,
                codigo,
                nombre,
                destino,
                inicioJornada,
                cierreJornada);
    }
}
