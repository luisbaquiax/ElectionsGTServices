package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.reserva.reservar.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.DatosElectorales;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoEleccion;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.application.port.out.ICentroRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.application.port.out.IMesaRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.application.port.out.IReservaRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Centro;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Mesa;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Reserva;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Territorio;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.application.port.out.IEleccionRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.models.Eleccion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.application.EscenarioSolicitudes.fallaCon;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ReservarLugarUseCaseTest {

    private static final Instant AHORA = DatosElectorales.LIMITE_EMPADRONAMIENTO.minusSeconds(1);
    private static final UUID SAGA = UUID.randomUUID();

    private final IReservaRepository reservas = mock(IReservaRepository.class);
    private final IEleccionRepository elecciones = mock(IEleccionRepository.class);
    private final ICentroRepository centros = mock(ICentroRepository.class);
    private final IMesaRepository mesas = mock(IMesaRepository.class);

    @BeforeEach
    void preparar() {
        eleccionEn(EstadoEleccion.PROGRAMADA);
        Mesa mesa = new Mesa(8L, 5, "M-1", 2, 0);
        when(centros.municipiosConCentros(1)).thenReturn(Set.of("0101"));
        when(centros.buscarPorId(5)).thenReturn(Optional.of(new Centro(
                5L,
                1,
                "C-1",
                "Centro",
                "Parque",
                new Territorio("01", "Guatemala", "0101", "Guatemala"),
                AHORA)));
        when(mesas.buscarConMasLugares(1, "0101")).thenReturn(Optional.of(8L));
        when(mesas.bloquear(8)).thenReturn(Optional.of(mesa));
        when(mesas.buscarPorId(8)).thenReturn(Optional.of(mesa));
        when(mesas.guardar(any())).thenAnswer(llamada -> llamada.getArgument(0));
        when(reservas.guardar(any())).thenAnswer(llamada -> llamada.getArgument(0));
    }

    @Test
    void ocupaElLugarYGuardaLaReserva() {
        ReservarLugarResult result = reservar(AHORA);

        assertThat(result).isEqualTo(
                new ReservarLugarResult(8, "M-1", "C-1", "Centro", "Parque", AHORA));
        verify(mesas).guardar(new Mesa(8L, 5, "M-1", 2, 1));
        verify(reservas).guardar(Reserva.nueva(SAGA, 1, 8, AHORA));
    }

    @Test
    void repetirlaDevuelveLaMismaMesaAunqueVencieraElPlazo() {
        when(reservas.buscar(SAGA)).thenReturn(Optional.of(Reserva.nueva(SAGA, 1, 8, AHORA)));

        assertThat(reservar(DatosElectorales.CIERRE).mesaId()).isEqualTo(8);
        verify(mesas, never()).guardar(any());
    }

    @Test
    void noReservaSiYaSeLibero() {
        when(reservas.buscar(SAGA)).thenReturn(Optional.of(Reserva.anulada(SAGA, AHORA)));

        fallaCon("reserva-liberada", () -> reservar(AHORA));
    }

    @Test
    void exigeUnaEleccionProgramadaYDentroDelPlazo() {
        fallaCon("plazo-vencido", () -> reservar(DatosElectorales.LIMITE_EMPADRONAMIENTO));
        eleccionEn(EstadoEleccion.ABIERTA);
        fallaCon("eleccion-estado-no-permitido", () -> reservar(AHORA));
        when(elecciones.bloquearCompartidaPorId(1)).thenReturn(Optional.empty());
        fallaCon("eleccion-no-encontrada", () -> reservar(AHORA));
        verify(mesas, never()).guardar(any());
    }

    private void eleccionEn(EstadoEleccion estado) {
        when(elecciones.bloquearCompartidaPorId(1)).thenReturn(Optional.of(new Eleccion(
                1L, "E-1", "Elección", DatosElectorales.calendario(), estado, 0, AHORA, AHORA)));
    }

    private ReservarLugarResult reservar(Instant ahora) {
        return new ReservarLugarUseCase(
                reservas,
                elecciones,
                centros,
                mesas,
                new AsignadorMesa(centros, mesas),
                Clock.fixed(ahora, ZoneOffset.UTC))
                .ejecutar(new ReservarLugarCommand(SAGA, 1, "0101"));
    }
}
