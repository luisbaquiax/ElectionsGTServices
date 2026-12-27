package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.usecases.crear.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoEleccion;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.DatosElectorales;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.application.port.out.IEleccionRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.models.Eleccion;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.ConflictException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CrearEleccionUseCaseTest {

    private static final Instant AHORA = Instant.parse("2027-01-01T06:00:00Z");
    private static final CrearEleccionCommand COMMAND = DatosElectorales.crearEleccion("E-1");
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
    private final CrearEleccionUseCase crear = new CrearEleccionUseCase(
            elecciones,
            new CrearEleccionValidator(elecciones),
            Clock.fixed(AHORA, ZoneOffset.UTC));

    @BeforeEach
    void devolverLoGuardado() {
        when(elecciones.guardar(any())).thenAnswer(llamada -> llamada.getArgument(0));
    }

    @Test
    void creaConLaHoraDelReloj() {
        CrearEleccionResult creada = crear.ejecutar(COMMAND);

        assertThat(creada.estado()).isEqualTo(EstadoEleccion.CONFIGURACION);
        ArgumentCaptor<Eleccion> guardada = ArgumentCaptor.forClass(Eleccion.class);
        verify(elecciones).guardar(guardada.capture());
        assertThat(guardada.getValue().creadaEn()).isEqualTo(AHORA);
    }

    @Test
    void distingueElCodigoRepetidoDeOtraEleccionEnCurso() {
        when(elecciones.existeSinPublicar()).thenReturn(true);
        noCrea("eleccion-en-curso");

        when(elecciones.buscar("E-1")).thenReturn(Optional.of(EXISTENTE));
        noCrea("eleccion-codigo-repetido");
    }

    private void noCrea(String codigo) {
        assertThatThrownBy(() -> crear.ejecutar(COMMAND))
                .isInstanceOfSatisfying(ConflictException.class, error ->
                        assertThat(error.getCode()).isEqualTo(codigo));
        verify(elecciones, never()).guardar(any());
    }
}
