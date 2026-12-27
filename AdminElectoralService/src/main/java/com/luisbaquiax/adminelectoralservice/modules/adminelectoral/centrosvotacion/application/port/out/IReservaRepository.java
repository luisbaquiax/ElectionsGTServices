package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.application.port.out;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Reserva;

import java.util.Optional;
import java.util.UUID;

public interface IReservaRepository {

    /**
     * Las operaciones de una misma SAGA esperan su turno hasta que termine la transacción,
     * aunque la reserva todavía no exista.
     */
    void bloquear(UUID sagaId);

    Optional<Reserva> buscar(UUID sagaId);

    Reserva guardar(Reserva reserva);
}
