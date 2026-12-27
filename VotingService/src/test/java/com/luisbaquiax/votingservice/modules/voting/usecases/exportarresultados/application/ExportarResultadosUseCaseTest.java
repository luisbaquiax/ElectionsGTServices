package com.luisbaquiax.votingservice.modules.voting.usecases.exportarresultados.application;

import com.luisbaquiax.votingservice.modules.voting.application.port.out.IMunicipioRepository;
import com.luisbaquiax.votingservice.modules.voting.application.port.out.IResultadosPdf;
import com.luisbaquiax.votingservice.modules.voting.domain.models.EstadoPublicacion;
import com.luisbaquiax.votingservice.modules.voting.usecases.EscenarioResultados;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static com.luisbaquiax.votingservice.modules.voting.usecases.EscenarioResultados.TODOS;
import static com.luisbaquiax.votingservice.modules.voting.usecases.EscenarioVotacion.fallaCon;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class ExportarResultadosUseCaseTest {

    private static final Map<String, String> NOMBRES =
            Map.of("01", "Guatemala", "0102", "Santa Catarina Pinula");

    private final EscenarioResultados escenario = new EscenarioResultados();
    private final IMunicipioRepository municipios = mock(IMunicipioRepository.class);
    private final IResultadosPdf pdf = mock(IResultadosPdf.class);

    @Test
    void exportaLosDefinitivosConLosNombresDeLosTerritorios() {
        escenario.estado(EstadoPublicacion.DEFINITIVO);
        when(municipios.nombrar(1)).thenReturn(NOMBRES);

        exportar();

        verify(pdf).generar(
                escenario.lector.definitivos("E-1", TODOS),
                NOMBRES);
    }

    @Test
    void noExportaLosPreliminares() {
        escenario.estado(EstadoPublicacion.PRELIMINAR);

        fallaCon("pdf-no-disponible", this::exportar);
        verifyNoInteractions(pdf);
    }

    private void exportar() {
        new ExportarResultadosUseCase(escenario.lector, municipios, pdf)
                .ejecutar(new ExportarResultadosQuery("E-1", TODOS));
    }
}
