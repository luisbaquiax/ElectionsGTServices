package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.reserva.reservar.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.application.port.out.ICentroRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.application.port.out.IMesaRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Mesa;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.Set;

import static com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.application.EscenarioSolicitudes.fallaCon;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AsignadorMesaTest {

    private final ICentroRepository centros = mock(ICentroRepository.class);
    private final IMesaRepository mesas = mock(IMesaRepository.class);
    private final AsignadorMesa asignador = new AsignadorMesa(centros, mesas);

    @BeforeEach
    void preparar() {
        when(centros.municipiosConCentros(1)).thenReturn(Set.of("0101"));
        when(mesas.guardar(any())).thenAnswer(llamada -> llamada.getArgument(0));
        when(mesas.bloquear(8)).thenReturn(Optional.of(new Mesa(8L, 5, "M-1", 2, 2)));
        when(mesas.bloquear(9)).thenReturn(Optional.of(new Mesa(9L, 5, "M-2", 2, 1)));
    }

    @Test
    void ocupaUnLugarEnLaMesaElegida() {
        when(mesas.buscarConMasLugares(1, "0101")).thenReturn(Optional.of(9L));

        assertThat(asignador.asignar(1, "0101")).isEqualTo(new Mesa(9L, 5, "M-2", 2, 2));
        verify(mesas).guardar(new Mesa(9L, 5, "M-2", 2, 2));
    }

    @Test
    void siLaMesaSeLlenaPruebaLaSiguiente() {
        when(mesas.buscarConMasLugares(1, "0101"))
                .thenReturn(Optional.of(8L), Optional.of(9L));

        assertThat(asignador.asignar(1, "0101").id()).isEqualTo(9);
    }

    @Test
    void rechazaSiTodasSeLlenaron() {
        when(mesas.buscarConMasLugares(1, "0101"))
                .thenReturn(Optional.of(8L), Optional.empty());

        fallaCon("sin-cupo", () -> asignador.asignar(1, "0101"));
        verify(mesas, never()).guardar(any());
    }

    @Test
    void rechazaUnMunicipioSinCentros() {
        fallaCon("municipio-sin-centros", () -> asignador.asignar(1, "0102"));
    }
}
