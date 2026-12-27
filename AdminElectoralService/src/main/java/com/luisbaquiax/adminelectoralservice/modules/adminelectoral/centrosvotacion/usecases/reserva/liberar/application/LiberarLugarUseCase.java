package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.reserva.liberar.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.application.port.out.IMesaRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.application.port.out.IReservaRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Mesa;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Reserva;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/** Compensación de la reserva. Repetirla no libera un segundo lugar. */
@Service
@RequiredArgsConstructor
public class LiberarLugarUseCase {

    private final IReservaRepository reservas;
    private final IMesaRepository mesas;
    private final Clock reloj;

    /** No comprueba el estado ni el plazo de la elección: compensar siempre debe ser posible. */
    @Transactional
    public void ejecutar(LiberarLugarCommand command) {
        UUID sagaId = command.sagaId();
        Instant ahora = reloj.instant();
        reservas.bloquear(sagaId);
        Optional<Reserva> reserva = reservas.buscar(sagaId);
        if (reserva.isEmpty())
            reservas.guardar(Reserva.anulada(sagaId, ahora));
        else if (reserva.get().estaVigente())
            liberar(reserva.get(), ahora);
    }

    private void liberar(Reserva reserva, Instant ahora) {
        Mesa mesa = mesas.bloquear(reserva.mesaId()).orElseThrow();
        mesas.guardar(mesa.liberarLugar());
        reservas.guardar(reserva.liberar(ahora));
    }
}
