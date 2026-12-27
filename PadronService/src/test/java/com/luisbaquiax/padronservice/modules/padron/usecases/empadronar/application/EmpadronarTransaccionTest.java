package com.luisbaquiax.padronservice.modules.padron.usecases.empadronar.application;

import com.luisbaquiax.electionsgt.eventos.mensajeria.publicacion.RegistroOutbox;
import com.luisbaquiax.padronservice.modules.padron.application.api.events.EmpadronamientoConfirmado;
import com.luisbaquiax.padronservice.modules.padron.application.port.out.IEleccionRepository;
import com.luisbaquiax.padronservice.modules.padron.application.port.out.IFalloProvocado;
import com.luisbaquiax.padronservice.modules.padron.application.port.out.IPadronRepository;
import com.luisbaquiax.padronservice.modules.padron.application.port.out.ISagaRepository;
import com.luisbaquiax.padronservice.modules.padron.domain.exceptions.AlreadyRegisteredToVoteException;
import com.luisbaquiax.padronservice.modules.padron.domain.exceptions.DeadlineExpiredException;
import com.luisbaquiax.padronservice.modules.padron.domain.exceptions.ElectionNotFoundException;
import com.luisbaquiax.padronservice.modules.padron.domain.exceptions.SagaTransitionNotAllowedException;
import com.luisbaquiax.padronservice.modules.padron.domain.models.EjecucionSaga;
import com.luisbaquiax.padronservice.modules.padron.domain.models.EstadoSaga;
import com.luisbaquiax.padronservice.modules.padron.domain.models.PasoSaga;
import com.luisbaquiax.padronservice.modules.shared.HoraReal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import static com.luisbaquiax.padronservice.modules.padron.Ejemplos.AHORA;
import static com.luisbaquiax.padronservice.modules.padron.Ejemplos.CUI;
import static com.luisbaquiax.padronservice.modules.padron.Ejemplos.ELECCION;
import static com.luisbaquiax.padronservice.modules.padron.Ejemplos.FALLO;
import static com.luisbaquiax.padronservice.modules.padron.Ejemplos.MESA;
import static com.luisbaquiax.padronservice.modules.padron.Ejemplos.POLITICA;
import static com.luisbaquiax.padronservice.modules.padron.Ejemplos.SAGA_ID;
import static com.luisbaquiax.padronservice.modules.padron.Ejemplos.ciudadano;
import static com.luisbaquiax.padronservice.modules.padron.Ejemplos.compensando;
import static com.luisbaquiax.padronservice.modules.padron.Ejemplos.empadronamiento;
import static com.luisbaquiax.padronservice.modules.padron.Ejemplos.iniciada;
import static com.luisbaquiax.padronservice.modules.padron.Ejemplos.reservando;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class EmpadronarTransaccionTest {

    private static final EmpadronarCommand COMMAND = new EmpadronarCommand("EG-2027", CUI);

    private final IEleccionRepository elecciones = mock();
    private final IPadronRepository padron = mock();
    private final ISagaRepository sagas = mock();
    private final IFalloProvocado falloProvocado = mock();
    private final RegistroOutbox outbox = mock();
    private final HoraReal hora = mock();

    @BeforeEach
    void preparar() {
        when(hora.ahora()).thenReturn(AHORA);
        when(elecciones.buscar("EG-2027")).thenReturn(Optional.of(ELECCION));
        when(sagas.guardar(any())).thenAnswer(llamada -> llamada.getArgument(0));
        when(padron.guardar(any())).thenReturn(empadronamiento(3L));
    }

    @Test
    void iniciaLaSagaSiLaSolicitudEsValida() {
        SolicitudIniciada solicitud = transaccion(AHORA).iniciar(COMMAND);

        assertThat(solicitud.eleccion()).isEqualTo(ELECCION);
        EjecucionSaga guardada = guardada();
        assertThat(guardada.id()).isEqualTo(solicitud.sagaId());
        assertThat(guardada.estado()).isEqualTo(EstadoSaga.INICIADA);
    }

    @Test
    void noLaIniciaSinEleccionConElPlazoVencidoOYaEmpadronado() {
        EmpadronarCommand otra = new EmpadronarCommand("OTRA", CUI);
        assertThatThrownBy(() -> transaccion(AHORA).iniciar(otra))
                .isInstanceOf(ElectionNotFoundException.class);
        assertThatThrownBy(() -> transaccion(ELECCION.limiteEmpadronamiento()).iniciar(COMMAND))
                .isInstanceOf(DeadlineExpiredException.class);
        when(padron.existe(1L, CUI)).thenReturn(true);
        assertThatThrownBy(() -> transaccion(AHORA).iniciar(COMMAND))
                .isInstanceOf(AlreadyRegisteredToVoteException.class);

        verify(sagas, never()).guardar(any());
    }

    @Test
    void preparaLaReserva() {
        when(sagas.bloquear(SAGA_ID)).thenReturn(Optional.of(iniciada()));

        transaccion(AHORA).prepararReserva(SAGA_ID);

        assertThat(guardada().paso()).isEqualTo(PasoSaga.RESERVAR_LUGAR);
    }

    @Test
    void registraPadronSagaYEvento() {
        when(sagas.bloquear(SAGA_ID)).thenReturn(Optional.of(reservando()));

        EmpadronarResult result = registrar();

        assertThat(result.mesa()).isEqualTo("M-2");
        assertThat(guardada().estado()).isEqualTo(EstadoSaga.COMPLETADA);
        verify(padron).guardar(empadronamiento(null));
        verify(falloProvocado).comprobar(CUI);
        verify(outbox).registrar(
                EmpadronamientoConfirmado.TIPO,
                3L,
                AHORA,
                new EmpadronamientoConfirmado(3L, 1L, "Elecciones 2027", CUI.valor(), "0101",
                        8L, "M-2", "Escuela Central", "Zona 1", AHORA));
    }

    @Test
    void noRegistraSiLaSagaYaSeEstabaCompensando() {
        when(sagas.bloquear(SAGA_ID)).thenReturn(Optional.of(compensando()));

        assertThatThrownBy(this::registrar)
                .isInstanceOf(SagaTransitionNotAllowedException.class);

        verifyNoInteractions(padron, outbox);
    }

    @Test
    void marcaElFalloSoloSiSigueEnCurso() {
        when(sagas.bloquear(SAGA_ID)).thenReturn(Optional.of(reservando()));
        transaccion(AHORA).fallar(SAGA_ID, FALLO);
        assertThat(guardada().estado()).isEqualTo(EstadoSaga.FALLIDA);
        assertThat(transaccion(AHORA).marcarReservaIncierta(SAGA_ID, FALLO)).isTrue();
        assertThat(transaccion(AHORA).marcarRegistroFallido(SAGA_ID, 8L, FALLO)).isTrue();

        when(sagas.bloquear(SAGA_ID))
                .thenReturn(Optional.of(reservando().completar(8L, AHORA)));
        transaccion(AHORA).fallar(SAGA_ID, FALLO);
        assertThat(transaccion(AHORA).marcarReservaIncierta(SAGA_ID, FALLO)).isFalse();
        assertThat(transaccion(AHORA).marcarRegistroFallido(SAGA_ID, 8L, FALLO)).isFalse();
        verify(sagas, times(3)).guardar(any());
    }

    private EmpadronarResult registrar() {
        return transaccion(AHORA).registrar(
                new SolicitudIniciada(SAGA_ID, ELECCION, CUI), ciudadano(), AHORA, MESA);
    }

    private EjecucionSaga guardada() {
        ArgumentCaptor<EjecucionSaga> captor = ArgumentCaptor.captor();
        verify(sagas).guardar(captor.capture());
        return captor.getValue();
    }

    private EmpadronarTransaccion transaccion(Instant ahora) {
        Clock reloj = Clock.fixed(ahora, ZoneOffset.UTC);
        return new EmpadronarTransaccion(
                elecciones,
                padron,
                sagas,
                new EmpadronarValidator(padron, reloj),
                falloProvocado,
                outbox,
                POLITICA,
                reloj,
                hora);
    }
}
