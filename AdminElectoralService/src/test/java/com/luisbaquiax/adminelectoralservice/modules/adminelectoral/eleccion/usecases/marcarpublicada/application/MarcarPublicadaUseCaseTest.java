package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.usecases.marcarpublicada.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.DatosElectorales;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoEleccion;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.application.port.out.IEleccionRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.models.Eleccion;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import static com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.application.EscenarioSolicitudes.fallaCon;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MarcarPublicadaUseCaseTest {

    private static final Instant AHORA = DatosElectorales.CIERRE.plusSeconds(60);

    private final IEleccionRepository elecciones = mock(IEleccionRepository.class);
    private final MarcarPublicadaUseCase marcar =
            new MarcarPublicadaUseCase(elecciones, Clock.fixed(AHORA, ZoneOffset.UTC));

    @Test
    void publicaUnaEleccionCerrada() {
        existe(EstadoEleccion.CERRADA);

        marcar.ejecutar(new MarcarPublicadaCommand(1));

        ArgumentCaptor<Eleccion> guardada = ArgumentCaptor.forClass(Eleccion.class);
        verify(elecciones).guardar(guardada.capture());
        assertThat(guardada.getValue().estado()).isEqualTo(EstadoEleccion.PUBLICADA);
    }

    @Test
    void siYaEstaPublicadaNoHaceNada() {
        existe(EstadoEleccion.PUBLICADA);

        marcar.ejecutar(new MarcarPublicadaCommand(1));

        verify(elecciones, never()).guardar(any());
    }

    @Test
    void rechazaUnaEleccionInexistenteOSinCerrar() {
        fallaCon("eleccion-no-encontrada", () -> marcar.ejecutar(new MarcarPublicadaCommand(1)));
        existe(EstadoEleccion.ABIERTA);
        fallaCon("transicion-no-permitida", () -> marcar.ejecutar(new MarcarPublicadaCommand(1)));
    }

    private void existe(EstadoEleccion estado) {
        when(elecciones.bloquearPorId(1)).thenReturn(Optional.of(new Eleccion(
                1L, "E-1", "Elección", DatosElectorales.calendario(), estado, 0, AHORA, AHORA)));
    }
}
