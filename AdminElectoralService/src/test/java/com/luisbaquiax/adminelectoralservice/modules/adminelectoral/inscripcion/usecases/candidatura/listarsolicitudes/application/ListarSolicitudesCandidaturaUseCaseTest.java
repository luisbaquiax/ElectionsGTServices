package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.listarsolicitudes.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.application.EscenarioSolicitudes;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.port.out.FiltroCandidaturas;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.EscenarioCandidaturas;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.pagination.SolicitudPagina;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ListarSolicitudesCandidaturaUseCaseTest {

    private final EscenarioCandidaturas c = new EscenarioCandidaturas();
    private final ListarSolicitudesCandidaturaUseCase listar =
            new ListarSolicitudesCandidaturaUseCase(c.candidaturas, c.detalle);

    @Test
    void unCiudadanoSoloVeLasSuyasYElPersonalFiltraPorEstado() {
        SolicitudPagina pagina = new SolicitudPagina(0, 20);
        when(c.candidaturas.listar(any(), any())).thenReturn(new Pagina<>(List.of(), 0, 20, 0));

        listar.ejecutar(new ListarSolicitudesCandidaturaQuery(
                null, null, null, EscenarioSolicitudes.CIUDADANO, pagina));
        listar.ejecutar(new ListarSolicitudesCandidaturaQuery(
                EstadoSolicitud.OBSERVADO, null, null, EscenarioSolicitudes.REVISOR, pagina));

        verify(c.candidaturas).listar(new FiltroCandidaturas(
                null, null, EscenarioSolicitudes.REPRESENTANTE, null, null), pagina);
        verify(c.candidaturas).listar(new FiltroCandidaturas(
                null, EstadoSolicitud.OBSERVADO, null, null, null), pagina);
    }
}
