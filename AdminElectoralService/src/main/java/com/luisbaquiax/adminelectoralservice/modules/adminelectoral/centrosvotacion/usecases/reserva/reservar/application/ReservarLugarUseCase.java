package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.reserva.reservar.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.application.port.out.ICentroRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.application.port.out.IMesaRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.application.port.out.IReservaRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Centro;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Mesa;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Reserva;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.application.port.out.IEleccionRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.exceptions.ElectionNotFoundException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.models.Eleccion;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;

/** Aparta un lugar para un empadronamiento. Es un paso de la SAGA que dirige PadronService. */
@Service
@RequiredArgsConstructor
public class ReservarLugarUseCase {

    private final IReservaRepository reservas;
    private final IEleccionRepository elecciones;
    private final ICentroRepository centros;
    private final IMesaRepository mesas;
    private final AsignadorMesa asignador;
    private final Clock reloj;

    /**
     * El lugar y la reserva se guardan juntos o no se guarda ninguno. Repetirla devuelve la
     * misma mesa, aunque el plazo ya haya vencido.
     */
    @Transactional
    public ReservarLugarResult ejecutar(ReservarLugarCommand command) {
        reservas.bloquear(command.sagaId());
        Reserva reserva = reservas.buscar(command.sagaId())
                .orElseGet(() -> reservar(command));
        reserva.exigirVigente();
        Mesa mesa = mesas.buscarPorId(reserva.mesaId()).orElseThrow();
        Centro centro = centros.buscarPorId(mesa.centroId()).orElseThrow();
        return ReservarLugarResult.desde(reserva, mesa, centro);
    }

    /** El bloqueo compartido impide que la elección cambie de estado mientras se reserva. */
    private Reserva reservar(ReservarLugarCommand command) {
        Eleccion eleccion = elecciones.bloquearCompartidaPorId(command.eleccionId())
                .orElseThrow(ElectionNotFoundException::new);
        Instant ahora = reloj.instant();
        eleccion.exigirEmpadronamiento(ahora);
        Mesa mesa = asignador.asignar(eleccion.id(), command.municipio());
        return reservas.guardar(
                Reserva.nueva(command.sagaId(), eleccion.id(), mesa.id(), ahora));
    }
}
