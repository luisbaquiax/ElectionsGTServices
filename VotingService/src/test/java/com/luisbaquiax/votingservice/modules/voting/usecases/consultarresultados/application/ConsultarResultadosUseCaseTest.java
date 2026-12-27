package com.luisbaquiax.votingservice.modules.voting.usecases.consultarresultados.application;

import com.luisbaquiax.votingservice.modules.shared.application.api.pagination.SolicitudPagina;
import com.luisbaquiax.votingservice.modules.voting.domain.models.EstadoPublicacion;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Nivel;
import com.luisbaquiax.votingservice.modules.voting.domain.models.ResultadoAmbito;
import com.luisbaquiax.votingservice.modules.voting.usecases.EscenarioResultados;
import org.junit.jupiter.api.Test;

import static com.luisbaquiax.votingservice.modules.voting.usecases.EscenarioResultados.TODOS;
import static com.luisbaquiax.votingservice.modules.voting.usecases.EscenarioVotacion.CIERRE;
import static com.luisbaquiax.votingservice.modules.voting.usecases.EscenarioVotacion.fallaCon;
import static org.assertj.core.api.Assertions.assertThat;

class ConsultarResultadosUseCaseTest {

    private final EscenarioResultados escenario = new EscenarioResultados();
    private final ConsultarResultadosUseCase consultar =
            new ConsultarResultadosUseCase(escenario.lector);

    @Test
    void devuelveLaPublicacionYPaginaLosAmbitos() {
        escenario.estado(EstadoPublicacion.PRELIMINAR);

        ConsultarResultadosResult resultados = consultar.ejecutar(
                new ConsultarResultadosQuery("E-1", TODOS, new SolicitudPagina(1, 2)));

        assertThat(resultados.eleccion()).isEqualTo("E-1");
        assertThat(resultados.estado()).isEqualTo(EstadoPublicacion.PRELIMINAR);
        assertThat(resultados.preliminaresEn()).isEqualTo(CIERRE);
        assertThat(resultados.ambitos().total()).isEqualTo(3);
        assertThat(resultados.ambitos().contenido())
                .extracting(ResultadoAmbito::nivel)
                .containsExactly(Nivel.MUNICIPAL);
    }

    @Test
    void noMuestraResultadosSinPublicar() {
        fallaCon("resultados-no-publicados", () -> consultar.ejecutar(
                new ConsultarResultadosQuery("E-1", TODOS, new SolicitudPagina(0, 10))));
    }
}
