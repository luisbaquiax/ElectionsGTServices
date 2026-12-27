package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.reserva.liberar.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.application.port.out.IMesaRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.application.port.out.IReservaRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Mesa;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Reserva;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class LiberarLugarUseCaseTest {

    private static final Instant AHORA = Instant.parse("2027-04-01T06:00:00Z");
    private static final UUID SAGA = UUID.randomUUID();
    private static final Reserva VIGENTE =
            Reserva.nueva(SAGA, 1, 8, AHORA.minusSeconds(60));

    private final IReservaRepository reservas = mock(IReservaRepository.class);
    private final IMesaRepository mesas = mock(IMesaRepository.class);
    private final LiberarLugarUseCase liberar =
            new LiberarLugarUseCase(reservas, mesas, Clock.fixed(AHORA, ZoneOffset.UTC));

    @Test
    void liberaElLugarDeUnaReservaVigente() {
        when(reservas.buscar(SAGA)).thenReturn(Optional.of(VIGENTE));
        when(mesas.bloquear(8)).thenReturn(Optional.of(new Mesa(8L, 5, "M-1", 2, 2)));

        liberar.ejecutar(new LiberarLugarCommand(SAGA));

        verify(mesas).guardar(new Mesa(8L, 5, "M-1", 2, 1));
        verify(reservas).guardar(VIGENTE.liberar(AHORA));
    }

    @Test
    void repetirlaNoLiberaOtroLugar() {
        when(reservas.buscar(SAGA)).thenReturn(Optional.of(VIGENTE.liberar(AHORA)));

        liberar.ejecutar(new LiberarLugarCommand(SAGA));

        verifyNoInteractions(mesas);
        verify(reservas, never()).guardar(any());
    }

    @Test
    void siLlegaAntesQueLaReservaLaDejaAnulada() {
        when(reservas.buscar(SAGA)).thenReturn(Optional.empty());

        liberar.ejecutar(new LiberarLugarCommand(SAGA));

        verify(reservas).guardar(Reserva.anulada(SAGA, AHORA));
        verifyNoInteractions(mesas);
    }
}
