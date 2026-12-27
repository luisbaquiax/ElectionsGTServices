package com.luisbaquiax.votingservice.modules.voting.usecases.helpers;

import com.luisbaquiax.votingservice.modules.voting.domain.models.EstadoPublicacion;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Nivel;
import com.luisbaquiax.votingservice.modules.voting.domain.models.ResultadoAmbito;
import com.luisbaquiax.votingservice.modules.voting.usecases.EscenarioResultados;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static com.luisbaquiax.votingservice.modules.voting.usecases.EscenarioResultados.TODOS;
import static com.luisbaquiax.votingservice.modules.voting.usecases.EscenarioVotacion.fallaCon;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

class LectorResultadosTest {

    private final EscenarioResultados escenario = new EscenarioResultados();
    private final LectorResultados lector = escenario.lector;

    @Test
    void calculaPorcentajesSobreTodasLasPapeletasDelAmbito() {
        escenario.estado(EstadoPublicacion.PRELIMINAR);

        List<ResultadoAmbito> ambitos = lector.publicados("E-1", TODOS).ambitos();

        assertThat(ambitos).extracting(ResultadoAmbito::nivel)
                .containsExactly(Nivel.NACIONAL, Nivel.DEPARTAMENTAL, Nivel.MUNICIPAL);
        ResultadoAmbito nacional = ambitos.getFirst();
        assertThat(nacional.papeletas()).isEqualTo(3);
        assertThat(nacional.porcentaje(2)).isEqualTo("66.67");
        assertThat(nacional.porcentaje(nacional.enBlanco())).isEqualTo("33.33");
        ResultadoAmbito vacio = ambitos.getLast();
        assertThat(vacio.candidaturas()).hasSize(1);
        assertThat(vacio.porcentaje(0)).isEqualTo("0.00");
    }

    @Test
    void noMuestraResultadosSinPublicar() {
        fallaCon("resultados-no-publicados", () -> lector.publicados("E-1", TODOS));
        when(escenario.resultados.buscar(1)).thenReturn(Optional.empty());
        fallaCon("resultados-no-publicados", () -> lector.definitivos("E-1", TODOS));
        fallaCon("eleccion-no-encontrada", () -> lector.publicados("OTRA", TODOS));
    }

    @Test
    void soloEntregaComoDefinitivosLosDefinitivos() {
        escenario.estado(EstadoPublicacion.PRELIMINAR);
        fallaCon("pdf-no-disponible", () -> lector.definitivos("E-1", TODOS));

        escenario.estado(EstadoPublicacion.DEFINITIVO);
        assertThat(lector.definitivos("E-1", TODOS).publicacion().estado())
                .isEqualTo(EstadoPublicacion.DEFINITIVO);
    }
}
