package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.usecases.modificar.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoEleccion;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.DatosElectorales;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.application.port.out.IEleccionRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.models.Eleccion;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ModificarEleccionUseCaseTest {

    private static final Instant AHORA = Instant.parse("2027-01-01T06:00:00Z");
    private static final Eleccion EXISTENTE = new Eleccion(
            1L,
            "E-1",
            "Elección",
            DatosElectorales.calendario(),
            EstadoEleccion.CONFIGURACION,
            2,
            AHORA.minusSeconds(60),
            AHORA.minusSeconds(60));

    private final IEleccionRepository elecciones = mock(IEleccionRepository.class);

    @Test
    void modificaSinPerderLaFechaDeCreacion() {
        when(elecciones.guardar(any())).thenAnswer(llamada -> llamada.getArgument(0));
        when(elecciones.bloquear("E-1")).thenReturn(Optional.of(EXISTENTE));

        ModificarEleccionResult modificada = new ModificarEleccionUseCase(
                elecciones,
                Clock.fixed(AHORA, ZoneOffset.UTC)).ejecutar(new ModificarEleccionCommand(
                        "E-1",
                        "Nuevo nombre",
                        DatosElectorales.LIMITE_PARTIDOS,
                        DatosElectorales.LIMITE_CANDIDATURAS,
                        DatosElectorales.LIMITE_EMPADRONAMIENTO,
                        DatosElectorales.INICIO,
                        DatosElectorales.CIERRE,
                        2));

        assertThat(modificada.nombre()).isEqualTo("Nuevo nombre");
        ArgumentCaptor<Eleccion> guardada = ArgumentCaptor.forClass(Eleccion.class);
        verify(elecciones).guardar(guardada.capture());
        assertThat(guardada.getValue().creadaEn()).isEqualTo(EXISTENTE.creadaEn());
        assertThat(guardada.getValue().actualizadaEn()).isEqualTo(AHORA);
    }
}
