package com.luisbaquiax.votingservice.modules.voting.usecases.consultarpapeleta.application;

import com.luisbaquiax.votingservice.modules.voting.usecases.EscenarioVotacion;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static com.luisbaquiax.votingservice.modules.voting.usecases.EscenarioVotacion.CUI;
import static com.luisbaquiax.votingservice.modules.voting.usecases.EscenarioVotacion.fallaCon;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

class ConsultarPapeletaUseCaseTest {

    private final EscenarioVotacion escenario = new EscenarioVotacion();
    private final ConsultarPapeletaUseCase consultar = new ConsultarPapeletaUseCase(
            escenario.buscador,
            escenario.padron,
            escenario.candidaturas,
            escenario.participaciones);

    @Test
    void muestraLasOpcionesDelMunicipioAsignadoYSiYaVoto() {
        ConsultarPapeletaResult papeleta = consultar("E-1");

        assertThat(papeleta.municipio()).isEqualTo("0101");
        assertThat(papeleta.candidaturas()).hasSize(2);
        assertThat(papeleta.yaVoto()).isFalse();

        when(escenario.participaciones.existe(1, CUI)).thenReturn(true);
        assertThat(consultar("E-1").yaVoto()).isTrue();
    }

    @Test
    void exigeEleccionYEmpadronamiento() {
        fallaCon("eleccion-no-encontrada", () -> consultar("OTRA"));

        when(escenario.padron.buscar(1, CUI)).thenReturn(Optional.empty());
        fallaCon("no-empadronado", () -> consultar("E-1"));
    }

    private ConsultarPapeletaResult consultar(String eleccion) {
        return consultar.ejecutar(new ConsultarPapeletaQuery(eleccion, CUI));
    }
}
