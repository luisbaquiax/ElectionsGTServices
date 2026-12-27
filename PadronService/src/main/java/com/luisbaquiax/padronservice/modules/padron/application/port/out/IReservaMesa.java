package com.luisbaquiax.padronservice.modules.padron.application.port.out;

import com.luisbaquiax.padronservice.modules.padron.domain.exceptions.ReservationTimeoutException;
import com.luisbaquiax.padronservice.modules.padron.domain.exceptions.ReservationUnavailableException;
import com.luisbaquiax.padronservice.modules.padron.domain.models.MesaReservada;
import com.luisbaquiax.padronservice.modules.shared.application.api.errors.ElectionsException;

import java.util.UUID;

/** Lugares de las mesas, que pertenecen a AdminElectoralService. No usar en una transacción. */
public interface IReservaMesa {

    /**
     * Reserva un lugar en el municipio. Repetirla con el mismo id devuelve la misma mesa.
     *
     * <p>Con {@code ReservationTimeoutException} o {@code ReservationUnavailableException} no se
     * sabe si el lugar quedó ocupado y hay que liberarlo. Cualquier otra
     * {@code ElectionsException} significa que no hubo reserva.
     */
    MesaReservada reservar(UUID sagaId, long eleccionId, String municipio);

    /** Hace un solo intento. Repetirla no libera un segundo lugar. */
    void liberar(UUID sagaId);
}
