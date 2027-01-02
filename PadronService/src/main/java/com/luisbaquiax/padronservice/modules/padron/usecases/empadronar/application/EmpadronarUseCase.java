package com.luisbaquiax.padronservice.modules.padron.usecases.empadronar.application;

import com.luisbaquiax.padronservice.modules.padron.application.port.out.IReservaMesa;
import com.luisbaquiax.padronservice.modules.padron.domain.exceptions.ReservationTimeoutException;
import com.luisbaquiax.padronservice.modules.padron.domain.exceptions.ReservationUnavailableException;
import com.luisbaquiax.padronservice.modules.padron.domain.models.MesaReservada;
import com.luisbaquiax.padronservice.modules.padron.usecases.helpers.Compensador;
import com.luisbaquiax.padronservice.modules.padron.usecases.helpers.Fallos;
import com.luisbaquiax.padronservice.modules.renap.application.api.CiudadanoResumen;
import com.luisbaquiax.padronservice.modules.shared.application.api.errors.ElectionsException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;
import java.util.function.BooleanSupplier;

/**
 * Dirige la SAGA de empadronamiento: valida en RENAP, reserva un lugar en AdminElectoralService y
 * registra al ciudadano en el padrón. Si algo falla después de pedir la reserva, libera el lugar.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EmpadronarUseCase {

    private final ValidadorCiudadano validadorCiudadano;
    private final IReservaMesa reservas;
    private final EmpadronarTransaccion transaccion;
    private final Compensador compensador;
    private final Clock reloj;

    // Sin @Transactional a propósito: llama a RENAP y a AdminElectoralService (ADR 0004). Cada
    // escritura es una transacción corta de EmpadronarTransaccion.
    public EmpadronarResult ejecutar(EmpadronarCommand command) {
        SolicitudIniciada solicitud = transaccion.iniciar(command);
        CiudadanoResumen ciudadano = validarEnRenap(solicitud);
        Instant verificadoEn = reloj.instant();
        MesaReservada mesa = reservar(solicitud, ciudadano);
        return registrar(solicitud, ciudadano, verificadoEn, mesa);
    }

    /**
     * Termina dejando constancia de que se va a reservar, antes de hacerlo.
     */
    private CiudadanoResumen validarEnRenap(SolicitudIniciada solicitud) {
        try {
            CiudadanoResumen ciudadano = validadorCiudadano.validar(
                    solicitud.ciudadano(),
                    solicitud.eleccion().inicioJornada());
            transaccion.prepararReserva(solicitud.sagaId());
            return ciudadano;
        } catch (RuntimeException ex) {
            fallar(solicitud.sagaId(), ex);
            throw ex;
        }
    }

    private MesaReservada reservar(SolicitudIniciada solicitud, CiudadanoResumen ciudadano) {
        try {
            return reservas.reservar(
                    solicitud.sagaId(),
                    solicitud.eleccion().id(),
                    ciudadano.codigoMunicipio());
        } catch (ReservationTimeoutException | ReservationUnavailableException ex) {
            compensarReservaIncierta(solicitud.sagaId(), ex);
            throw ex;
        } catch (ElectionsException ex) {
            // Respuesta definitiva, por ejemplo sin cupo: no hay lugar que liberar.
            fallar(solicitud.sagaId(), ex);
            throw ex;
        } catch (RuntimeException ex) {
            compensarReservaIncierta(solicitud.sagaId(), ex);
            throw ex;
        }
    }

    private EmpadronarResult registrar(
            SolicitudIniciada solicitud,
            CiudadanoResumen ciudadano,
            Instant verificadoEn,
            MesaReservada mesa) {

        try {
            return transaccion.registrar(solicitud, ciudadano, verificadoEn, mesa);
        } catch (RuntimeException ex) {
            compensar(
                    solicitud.sagaId(),
                    ex,
                    () -> transaccion.marcarRegistroFallido(
                            solicitud.sagaId(),
                            mesa.mesaId(),
                            Fallos.desde(ex)));
            throw ex;
        }
    }

    private void compensarReservaIncierta(UUID sagaId, RuntimeException original) {
        compensar(
                sagaId,
                original,
                () -> transaccion.marcarReservaIncierta(sagaId, Fallos.desde(original)));
    }

    /**
     * Un error al compensar no oculta el original: el proceso programado retoma la SAGA.
     *
     * @param marcar devuelve falso si la SAGA ya no estaba en curso y no hay que liberar
     */
    private void compensar(UUID sagaId, RuntimeException original, BooleanSupplier marcar) {
        try {
            if (marcar.getAsBoolean())
                compensador.liberar(sagaId);
        } catch (RuntimeException ex) {
            log.error("SAGA {}: la compensación queda pendiente", sagaId, ex);
            original.addSuppressed(ex);
        }
    }

    private void fallar(UUID sagaId, RuntimeException original) {
        try {
            transaccion.fallar(sagaId, Fallos.desde(original));
        } catch (RuntimeException ex) {
            log.error("SAGA {}: no se pudo guardar el fallo", sagaId, ex);
            original.addSuppressed(ex);
        }
    }
}
