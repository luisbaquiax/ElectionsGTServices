package com.luisbaquiax.padronservice.modules.padron.usecases.helpers;

import com.luisbaquiax.padronservice.modules.padron.application.port.out.IReservaMesa;
import com.luisbaquiax.padronservice.modules.padron.application.port.out.ISagaRepository;
import com.luisbaquiax.padronservice.modules.padron.domain.models.EjecucionSaga;
import com.luisbaquiax.padronservice.modules.padron.domain.models.EstadoSaga;
import com.luisbaquiax.padronservice.modules.shared.HoraReal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.web.client.ResourceAccessException;

import java.util.Optional;

import static com.luisbaquiax.padronservice.modules.padron.Ejemplos.AHORA;
import static com.luisbaquiax.padronservice.modules.padron.Ejemplos.POLITICA;
import static com.luisbaquiax.padronservice.modules.padron.Ejemplos.SAGA_ID;
import static com.luisbaquiax.padronservice.modules.padron.Ejemplos.compensando;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CompensadorTest {

    private final IReservaMesa reservas = mock();
    private final ISagaRepository sagas = mock();
    private final HoraReal hora = mock();
    private final Compensador compensador =
            new Compensador(reservas, new RegistroCompensacion(sagas, POLITICA, hora));

    @BeforeEach
    void preparar() {
        when(hora.ahora()).thenReturn(AHORA);
        when(sagas.bloquear(SAGA_ID)).thenReturn(Optional.of(compensando()));
    }

    @Test
    void alLiberarQuedaCompensada() {
        compensador.liberar(SAGA_ID);

        verify(reservas).liberar(SAGA_ID);
        assertThat(guardada().estado()).isEqualTo(EstadoSaga.COMPENSADA);
    }

    @Test
    void siFallaSigueCompensandoYSeReintenta() {
        doThrow(new ResourceAccessException("sin red")).when(reservas).liberar(SAGA_ID);

        compensador.liberar(SAGA_ID);

        assertThat(guardada().estado()).isEqualTo(EstadoSaga.COMPENSANDO);
        assertThat(guardada().intentos()).isEqualTo(1);
        assertThat(guardada().proximoIntentoEn()).isEqualTo(AHORA.plusSeconds(5));
    }

    @Test
    void siOtraInstanciaYaLaConfirmoNoCambiaNada() {
        when(sagas.bloquear(SAGA_ID))
                .thenReturn(Optional.of(compensando().confirmarLiberacion(AHORA)));

        compensador.liberar(SAGA_ID);

        verify(sagas, never()).guardar(any());
    }

    private EjecucionSaga guardada() {
        ArgumentCaptor<EjecucionSaga> captor = ArgumentCaptor.captor();
        verify(sagas).guardar(captor.capture());
        return captor.getValue();
    }
}
