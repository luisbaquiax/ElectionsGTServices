package com.luisbaquiax.padronservice.modules.padron.usecases.empadronar.application;

import com.luisbaquiax.electionsgt.eventos.contexto.ContextoTraza;
import com.luisbaquiax.electionsgt.eventos.mensajeria.publicacion.RegistroOutbox;
import com.luisbaquiax.padronservice.modules.padron.application.api.events.EmpadronamientoConfirmado;
import com.luisbaquiax.padronservice.modules.padron.application.port.out.IEleccionRepository;
import com.luisbaquiax.padronservice.modules.padron.application.port.out.IFalloProvocado;
import com.luisbaquiax.padronservice.modules.padron.application.port.out.IPadronRepository;
import com.luisbaquiax.padronservice.modules.padron.application.port.out.ISagaRepository;
import com.luisbaquiax.padronservice.modules.padron.domain.exceptions.ElectionNotFoundException;
import com.luisbaquiax.padronservice.modules.padron.domain.models.EjecucionSaga;
import com.luisbaquiax.padronservice.modules.padron.domain.models.EleccionReferencia;
import com.luisbaquiax.padronservice.modules.padron.domain.models.Empadronamiento;
import com.luisbaquiax.padronservice.modules.padron.domain.models.Fallo;
import com.luisbaquiax.padronservice.modules.padron.domain.models.MesaReservada;
import com.luisbaquiax.padronservice.modules.padron.domain.services.PoliticaRecuperacion;
import com.luisbaquiax.padronservice.modules.renap.application.api.CiudadanoResumen;
import com.luisbaquiax.padronservice.modules.shared.HoraReal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

/**
 * Las transacciones cortas de la SAGA. Cada una bloquea la ejecución y la lee de nuevo: si tardó
 * demasiado, el proceso programado pudo retomarla.
 */
@Component
@RequiredArgsConstructor
class EmpadronarTransaccion {

    private final IEleccionRepository elecciones;
    private final IPadronRepository padron;
    private final ISagaRepository sagas;
    private final EmpadronarValidator validator;
    private final IFalloProvocado falloProvocado;
    private final RegistroOutbox outbox;
    private final PoliticaRecuperacion politica;
    private final Clock reloj;
    private final HoraReal hora;

    @Transactional
    public SolicitudIniciada iniciar(EmpadronarCommand command) {
        EleccionReferencia eleccion = elecciones.buscar(command.eleccion())
                .orElseThrow(ElectionNotFoundException::new);
        validator.validar(eleccion, command.ciudadano());
        EjecucionSaga saga = sagas.guardar(EjecucionSaga.iniciar(
                UUID.randomUUID(),
                eleccion.id(),
                command.ciudadano(),
                ContextoTraza.actual(),
                politica,
                hora.ahora()));
        return new SolicitudIniciada(saga.id(), eleccion, command.ciudadano());
    }

    @Transactional
    public void prepararReserva(UUID sagaId) {
        sagas.guardar(bloquear(sagaId).prepararReserva(politica, hora.ahora()));
    }

    /**
     * Padrón, SAGA COMPLETADA y evento se confirman juntos o no se guarda ninguno. Si la SAGA ya
     * se compensó, la transición falla y no se registra a nadie sin lugar.
     *
     * @param verificadoEn cuándo respondió RENAP
     */
    @Transactional
    public EmpadronarResult registrar(
            SolicitudIniciada solicitud,
            CiudadanoResumen ciudadano,
            Instant verificadoEn,
            MesaReservada mesa) {

        sagas.guardar(bloquear(solicitud.sagaId()).completar(mesa.mesaId(), hora.ahora()));
        Empadronamiento registrado = padron.guardar(new Empadronamiento(
                null,
                solicitud.sagaId(),
                solicitud.eleccion().id(),
                ciudadano.cui(),
                mesa,
                ciudadano.codigoDepartamento(),
                ciudadano.codigoMunicipio(),
                ciudadano.habilitado(),
                verificadoEn,
                reloj.instant()));
        falloProvocado.comprobar(ciudadano.cui());
        outbox.registrar(
                EmpadronamientoConfirmado.TIPO,
                registrado.id(),
                registrado.registradoEn(),
                confirmado(registrado, solicitud.eleccion()));
        return EmpadronarResult.desde(registrado);
    }

    @Transactional
    public void fallar(UUID sagaId, Fallo motivo) {
        sagas.bloquear(sagaId)
                .filter(EjecucionSaga::estaIniciada)
                .map(saga -> saga.fallar(motivo, hora.ahora()))
                .ifPresent(sagas::guardar);
    }

    /** @return si la SAGA seguía en curso y hay que liberar el lugar */
    @Transactional
    public boolean marcarReservaIncierta(UUID sagaId, Fallo motivo) {
        return sagas.bloquear(sagaId)
                .filter(EjecucionSaga::estaIniciada)
                .map(saga -> saga.compensarReservaIncierta(motivo, politica, hora.ahora()))
                .map(sagas::guardar)
                .isPresent();
    }

    /** @return si la SAGA seguía en curso y hay que liberar el lugar */
    @Transactional
    public boolean marcarRegistroFallido(UUID sagaId, long mesaId, Fallo motivo) {
        return sagas.bloquear(sagaId)
                .filter(EjecucionSaga::estaIniciada)
                .map(saga -> saga.compensarRegistroFallido(
                        mesaId, motivo, politica, hora.ahora()))
                .map(sagas::guardar)
                .isPresent();
    }

    private EjecucionSaga bloquear(UUID sagaId) {
        return sagas.bloquear(sagaId).orElseThrow();
    }

    private static EmpadronamientoConfirmado confirmado(
            Empadronamiento empadronamiento,
            EleccionReferencia eleccion) {

        MesaReservada mesa = empadronamiento.mesa();
        return new EmpadronamientoConfirmado(
                empadronamiento.id(),
                eleccion.id(),
                eleccion.nombre(),
                empadronamiento.ciudadano().valor(),
                empadronamiento.municipio(),
                mesa.mesaId(),
                mesa.mesa(),
                mesa.nombreCentro(),
                mesa.direccion(),
                empadronamiento.registradoEn());
    }
}
