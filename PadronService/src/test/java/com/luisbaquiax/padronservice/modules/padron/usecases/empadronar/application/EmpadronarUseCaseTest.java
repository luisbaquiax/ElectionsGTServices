package com.luisbaquiax.padronservice.modules.padron.usecases.empadronar.application;

import com.luisbaquiax.padronservice.modules.padron.application.port.out.IReservaMesa;
import com.luisbaquiax.padronservice.modules.padron.domain.exceptions.AlreadyRegisteredToVoteException;
import com.luisbaquiax.padronservice.modules.padron.domain.exceptions.CitizenDisabledException;
import com.luisbaquiax.padronservice.modules.padron.domain.exceptions.NoCapacityException;
import com.luisbaquiax.padronservice.modules.padron.domain.exceptions.ReservationTimeoutException;
import com.luisbaquiax.padronservice.modules.padron.domain.exceptions.ReservationUnavailableException;
import com.luisbaquiax.padronservice.modules.padron.domain.models.Fallo;
import com.luisbaquiax.padronservice.modules.padron.usecases.helpers.Compensador;
import com.luisbaquiax.padronservice.modules.padron.usecases.helpers.Fallos;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import java.time.Clock;
import java.time.ZoneOffset;
import java.util.List;

import static com.luisbaquiax.padronservice.modules.padron.Ejemplos.AHORA;
import static com.luisbaquiax.padronservice.modules.padron.Ejemplos.CUI;
import static com.luisbaquiax.padronservice.modules.padron.Ejemplos.ELECCION;
import static com.luisbaquiax.padronservice.modules.padron.Ejemplos.JORNADA;
import static com.luisbaquiax.padronservice.modules.padron.Ejemplos.MESA;
import static com.luisbaquiax.padronservice.modules.padron.Ejemplos.SAGA_ID;
import static com.luisbaquiax.padronservice.modules.padron.Ejemplos.ciudadano;
import static com.luisbaquiax.padronservice.modules.padron.Ejemplos.empadronamiento;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class EmpadronarUseCaseTest {

    private static final EmpadronarCommand COMMAND = new EmpadronarCommand("EG-2027", CUI);
    private static final SolicitudIniciada SOLICITUD =
            new SolicitudIniciada(SAGA_ID, ELECCION, CUI);

    private final ValidadorCiudadano validador = mock();
    private final IReservaMesa reservas = mock();
    private final EmpadronarTransaccion transaccion = mock();
    private final Compensador compensador = mock();
    private final EmpadronarUseCase useCase = new EmpadronarUseCase(
            validador,
            reservas,
            transaccion,
            compensador,
            Clock.fixed(AHORA, ZoneOffset.UTC));

    @BeforeEach
    void preparar() {
        when(transaccion.iniciar(COMMAND)).thenReturn(SOLICITUD);
        when(validador.validar(CUI, JORNADA)).thenReturn(ciudadano());
        when(reservas.reservar(SAGA_ID, 1L, "0101")).thenReturn(MESA);
        when(transaccion.marcarReservaIncierta(any(), any())).thenReturn(true);
        when(transaccion.marcarRegistroFallido(any(), anyLong(), any())).thenReturn(true);
    }

    @Test
    void dejaConstanciaAntesDeReservarYLuegoRegistra() {
        EmpadronarResult esperado = EmpadronarResult.desde(empadronamiento(3L));
        when(transaccion.registrar(SOLICITUD, ciudadano(), AHORA, MESA)).thenReturn(esperado);

        assertThat(useCase.ejecutar(COMMAND)).isEqualTo(esperado);

        InOrder orden = inOrder(transaccion, validador, reservas);
        orden.verify(transaccion).iniciar(COMMAND);
        orden.verify(validador).validar(CUI, JORNADA);
        orden.verify(transaccion).prepararReserva(SAGA_ID);
        orden.verify(reservas).reservar(SAGA_ID, 1L, "0101");
        orden.verify(transaccion).registrar(SOLICITUD, ciudadano(), AHORA, MESA);
        verifyNoInteractions(compensador);
    }

    @Test
    void siRenapRechazaNoReserva() {
        RuntimeException rechazo = new CitizenDisabledException();
        when(validador.validar(CUI, JORNADA)).thenThrow(rechazo);

        assertThatThrownBy(() -> useCase.ejecutar(COMMAND)).isSameAs(rechazo);

        verify(transaccion).fallar(SAGA_ID, Fallos.desde(rechazo));
        verifyNoInteractions(reservas, compensador);
    }

    @Test
    void sinCupoFallaSinCompensar() {
        RuntimeException rechazo = new NoCapacityException();
        when(reservas.reservar(SAGA_ID, 1L, "0101")).thenThrow(rechazo);

        assertThatThrownBy(() -> useCase.ejecutar(COMMAND)).isSameAs(rechazo);

        verify(transaccion).fallar(SAGA_ID, new Fallo("sin-cupo", rechazo.getMessage()));
        verifyNoInteractions(compensador);
    }

    @Test
    void laReservaSinRespuestaSeCompensa() {
        for (RuntimeException incierta : List.of(
                new ReservationTimeoutException(null),
                new ReservationUnavailableException(null),
                new IllegalArgumentException("inesperada"))) {
            doThrow(incierta).when(reservas).reservar(SAGA_ID, 1L, "0101");

            assertThatThrownBy(() -> useCase.ejecutar(COMMAND)).isSameAs(incierta);

            verify(transaccion).marcarReservaIncierta(SAGA_ID, Fallos.desde(incierta));
        }
        verify(compensador, times(3)).liberar(SAGA_ID);
        verify(transaccion, never()).fallar(any(), any());
    }

    @Test
    void siFallaElPadronLiberaElLugarYRelanzaElMismoError() {
        RuntimeException error = new AlreadyRegisteredToVoteException();
        when(transaccion.registrar(SOLICITUD, ciudadano(), AHORA, MESA)).thenThrow(error);

        assertThatThrownBy(() -> useCase.ejecutar(COMMAND)).isSameAs(error);

        verify(transaccion).marcarRegistroFallido(SAGA_ID, 8L, Fallos.desde(error));
        verify(compensador).liberar(SAGA_ID);
    }

    /** Por ejemplo, si se confirmó pero se perdió la respuesta de la base. */
    @Test
    void noLiberaSiLaSagaYaNoEstabaEnCurso() {
        RuntimeException error = new IllegalStateException("conexión perdida");
        when(transaccion.registrar(SOLICITUD, ciudadano(), AHORA, MESA)).thenThrow(error);
        when(transaccion.marcarRegistroFallido(any(), anyLong(), any())).thenReturn(false);

        assertThatThrownBy(() -> useCase.ejecutar(COMMAND)).isSameAs(error);

        verifyNoInteractions(compensador);
    }

    @Test
    void unErrorAlCompensarNoOcultaElOriginal() {
        RuntimeException original = new ReservationTimeoutException(null);
        RuntimeException otro = new IllegalStateException("base caída");
        when(reservas.reservar(SAGA_ID, 1L, "0101")).thenThrow(original);
        doThrow(otro).when(compensador).liberar(SAGA_ID);

        assertThatThrownBy(() -> useCase.ejecutar(COMMAND)).isSameAs(original);
        assertThat(original.getSuppressed()).containsExactly(otro);
    }

    @Test
    void unErrorAlGuardarElFalloNoOcultaElOriginal() {
        RuntimeException original = new CitizenDisabledException();
        RuntimeException otro = new IllegalStateException("base caída");
        when(validador.validar(CUI, JORNADA)).thenThrow(original);
        doThrow(otro).when(transaccion).fallar(any(), any());

        assertThatThrownBy(() -> useCase.ejecutar(COMMAND)).isSameAs(original);
        assertThat(original.getSuppressed()).containsExactly(otro);
    }
}
