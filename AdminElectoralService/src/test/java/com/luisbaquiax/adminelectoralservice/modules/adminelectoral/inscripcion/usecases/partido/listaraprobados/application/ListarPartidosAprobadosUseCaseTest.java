package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.listaraprobados.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.application.EscenarioSolicitudes;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.port.out.FiltroPartidos;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.pagination.SolicitudPagina;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ListarPartidosAprobadosUseCaseTest {

    private final EscenarioSolicitudes e = new EscenarioSolicitudes();

    @Test
    void soloListaAprobadosDeLaEleccion() {
        SolicitudPagina pagina = new SolicitudPagina(0, 20);
        when(e.partidos.listar(any(), any())).thenReturn(new Pagina<>(List.of(), 0, 20, 0));

        new ListarPartidosAprobadosUseCase(e.elecciones, e.partidos)
                .ejecutar(new ListarPartidosAprobadosQuery("E-1", pagina));

        verify(e.partidos).listar(
                new FiltroPartidos(1L, EstadoSolicitud.APROBADO, null), pagina);
    }
}
