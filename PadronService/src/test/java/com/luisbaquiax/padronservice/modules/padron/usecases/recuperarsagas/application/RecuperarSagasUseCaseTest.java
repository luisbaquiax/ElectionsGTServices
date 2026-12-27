package com.luisbaquiax.padronservice.modules.padron.usecases.recuperarsagas.application;

import com.luisbaquiax.electionsgt.eventos.contexto.ContextoTraza;
import com.luisbaquiax.padronservice.modules.padron.application.port.out.ISagaRepository;
import com.luisbaquiax.padronservice.modules.padron.usecases.helpers.Compensador;
import com.luisbaquiax.padronservice.modules.shared.HoraReal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

import static com.luisbaquiax.padronservice.modules.padron.Ejemplos.AHORA;
import static com.luisbaquiax.padronservice.modules.padron.Ejemplos.POLITICA;
import static com.luisbaquiax.padronservice.modules.padron.Ejemplos.SAGA_ID;
import static com.luisbaquiax.padronservice.modules.padron.Ejemplos.compensando;
import static com.luisbaquiax.padronservice.modules.padron.Ejemplos.iniciada;
import static com.luisbaquiax.padronservice.modules.padron.Ejemplos.reservando;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class RecuperarSagasUseCaseTest {

    private final ISagaRepository sagas = mock();
    private final Compensador compensador = mock();
    private final HoraReal hora = mock();
    private final RecuperarSagasUseCase useCase = new RecuperarSagasUseCase(
            new RecuperarSagasTransaccion(sagas, POLITICA, hora),
            compensador,
            POLITICA);

    @BeforeEach
    void preparar() {
        when(hora.ahora()).thenReturn(AHORA);
        when(sagas.guardar(any())).thenAnswer(llamada -> llamada.getArgument(0));
    }

    @Test
    void liberaLasQuePudieronReservarConSuTrazaOriginal() {
        AtomicReference<String> traza = new AtomicReference<>();
        doAnswer(_ -> {
            traza.set(ContextoTraza.actual());
            return null;
        }).when(compensador).liberar(SAGA_ID);
        when(sagas.bloquearSiguiente(AHORA))
                .thenReturn(Optional.of(reservando()))
                .thenReturn(Optional.empty());

        useCase.ejecutar();

        verify(compensador).liberar(SAGA_ID);
        assertThat(traza).hasValue("traza-1");
        assertThat(ContextoTraza.actual()).isNull();
    }

    @Test
    void laQueNoLlegoAReservarSoloFalla() {
        when(sagas.bloquearSiguiente(AHORA))
                .thenReturn(Optional.of(iniciada()))
                .thenReturn(Optional.empty());

        useCase.ejecutar();

        verifyNoInteractions(compensador);
    }

    @Test
    void noSuperaElLote() {
        when(sagas.bloquearSiguiente(AHORA)).thenReturn(Optional.of(compensando()));

        useCase.ejecutar();

        verify(compensador, times(3)).liberar(SAGA_ID);
    }
}
