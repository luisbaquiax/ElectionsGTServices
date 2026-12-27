package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.exceptions.ReservationReleasedException;

import java.time.Instant;
import java.util.UUID;

/**
 * Lugar apartado en una mesa para un empadronamiento en curso. El id de la SAGA la identifica,
 * así que repetir una operación no ocupa ni libera otro lugar.
 *
 * @param eleccionId nulo si se liberó antes de existir
 * @param mesaId     nulo si se liberó antes de existir
 */
public record Reserva(
        UUID sagaId,
        Long eleccionId,
        Long mesaId,
        EstadoReserva estado,
        Instant reservadaEn,
        Instant liberadaEn) {

    public static Reserva nueva(UUID sagaId, long eleccionId, long mesaId, Instant ahora) {
        return new Reserva(sagaId, eleccionId, mesaId, EstadoReserva.RESERVADA, ahora, null);
    }

    /** La liberación llegó primero: queda registrada para rechazar una reserva tardía. */
    public static Reserva anulada(UUID sagaId, Instant ahora) {
        return new Reserva(sagaId, null, null, EstadoReserva.LIBERADA, null, ahora);
    }

    public Reserva liberar(Instant ahora) {
        exigirVigente();
        return new Reserva(
                sagaId,
                eleccionId,
                mesaId,
                EstadoReserva.LIBERADA,
                reservadaEn,
                ahora);
    }

    public boolean estaVigente() {
        return estado == EstadoReserva.RESERVADA;
    }

    /** Una reserva liberada no se puede volver a ocupar. */
    public void exigirVigente() {
        if (!estaVigente())
            throw new ReservationReleasedException();
    }
}
