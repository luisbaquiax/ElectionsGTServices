package com.luisbaquiax.votingservice.modules.voting.usecases.verificarresultados.application;

import com.luisbaquiax.votingservice.modules.shared.application.api.pagination.SolicitudPagina;
import com.luisbaquiax.votingservice.modules.voting.usecases.EscenarioResultados;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Optional;

import static com.luisbaquiax.votingservice.modules.voting.usecases.EscenarioVotacion.fallaCon;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

class VerificarResultadosUseCaseTest {

    private static final SolicitudPagina PAGINA = new SolicitudPagina(0, 100);

    private final EscenarioResultados escenario = new EscenarioResultados();
    private final VerificarResultadosUseCase verificador = new VerificarResultadosUseCase(
            escenario.buscador,
            escenario.padron,
            escenario.participaciones,
            escenario.papeletas,
            escenario.resultados);

    @Test
    void laVerificacionComparaPapeletasYVotos() {
        VerificarResultadosResult correcta = verificar("E-1");
        assertThat(correcta.coincide()).isTrue();
        assertThat(correcta.ambitos().total()).isEqualTo(3);
        assertThat(correcta.ambitos().contenido().getFirst().papeletas()).isEqualTo(3);

        when(escenario.participaciones.contar(1)).thenReturn(4L);
        assertThat(verificar("E-1").coincide()).isFalse();

        when(escenario.papeletas.contarPorMunicipio(1)).thenReturn(
                Map.of("0101", 3L, "0102", 1L));
        VerificarResultadosResult descuadrada = verificar("E-1");
        assertThat(descuadrada.coincide()).isFalse();
        assertThat(descuadrada.ambitos().contenido().getLast().coincide()).isFalse();
    }

    @Test
    void laVerificacionExigeElEscrutinio() {
        when(escenario.resultados.buscar(1)).thenReturn(Optional.empty());

        fallaCon("escrutinio-no-disponible", () -> verificar("E-1"));
        fallaCon("eleccion-no-encontrada", () -> verificar("OTRA"));
    }

    private VerificarResultadosResult verificar(String eleccion) {
        return verificador.ejecutar(new VerificarResultadosQuery(eleccion, PAGINA));
    }
}
