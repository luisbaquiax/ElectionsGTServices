package com.luisbaquiax.votingservice.modules.voting.usecases.publicarresultados.application;

import com.luisbaquiax.electionsgt.eventos.mensajeria.publicacion.RegistroOutbox;
import com.luisbaquiax.votingservice.modules.voting.application.api.events.ResultadosDefinitivosPublicados;
import com.luisbaquiax.votingservice.modules.voting.domain.models.EstadoPublicacion;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Publicacion;
import com.luisbaquiax.votingservice.modules.voting.usecases.EscenarioResultados;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.ZoneOffset;
import java.util.Optional;

import static com.luisbaquiax.votingservice.modules.voting.usecases.EscenarioVotacion.CIERRE;
import static com.luisbaquiax.votingservice.modules.voting.usecases.EscenarioVotacion.fallaCon;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class PublicarResultadosUseCaseTest {

    private final EscenarioResultados escenario = new EscenarioResultados();
    private final RegistroOutbox outbox = mock(RegistroOutbox.class);
    private final PublicarResultadosUseCase publicar = new PublicarResultadosUseCase(
            escenario.buscador,
            escenario.resultados,
            outbox,
            Clock.fixed(CIERRE, ZoneOffset.UTC));

    @Test
    void publicaPreliminaresYLuegoDefinitivos() {
        PublicarResultadosResult preliminar = publicar("E-1", EstadoPublicacion.PRELIMINAR);

        assertThat(preliminar.estado()).isEqualTo(EstadoPublicacion.PRELIMINAR);
        assertThat(preliminar.publicadoEn()).isEqualTo(CIERRE);
        verifyNoInteractions(outbox);

        when(escenario.resultados.bloquear(1)).thenReturn(Optional.of(
                new Publicacion(1, EstadoPublicacion.PRELIMINAR, CIERRE, CIERRE, null)));
        PublicarResultadosResult definitiva = publicar("E-1", EstadoPublicacion.DEFINITIVO);
        assertThat(definitiva.publicadoEn()).isEqualTo(CIERRE);
        verify(escenario.resultados).actualizar(
                new Publicacion(1, EstadoPublicacion.DEFINITIVO, CIERRE, CIERRE, CIERRE));
        verify(outbox).registrar(
                ResultadosDefinitivosPublicados.TIPO,
                1L,
                CIERRE,
                new ResultadosDefinitivosPublicados(1, CIERRE));
    }

    @Test
    void rechazaPublicarFueraDeOrdenORepetir() {
        fallaCon("publicacion-no-permitida",
                () -> publicar("E-1", EstadoPublicacion.DEFINITIVO));
        escenario.estado(EstadoPublicacion.PRELIMINAR);
        fallaCon("publicacion-no-permitida",
                () -> publicar("E-1", EstadoPublicacion.PRELIMINAR));
        escenario.estado(EstadoPublicacion.DEFINITIVO);
        fallaCon("publicacion-no-permitida",
                () -> publicar("E-1", EstadoPublicacion.DEFINITIVO));
        when(escenario.resultados.bloquear(1)).thenReturn(Optional.empty());
        fallaCon("escrutinio-no-disponible",
                () -> publicar("E-1", EstadoPublicacion.PRELIMINAR));
        fallaCon("eleccion-no-encontrada",
                () -> publicar("OTRA", EstadoPublicacion.PRELIMINAR));
        verify(escenario.resultados, never()).actualizar(any());
        verifyNoInteractions(outbox);
    }

    private PublicarResultadosResult publicar(String eleccion, EstadoPublicacion destino) {
        return publicar.ejecutar(new PublicarResultadosCommand(eleccion, destino));
    }
}
