package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.listarsolicitudes.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.application.EscenarioSolicitudes;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.port.out.FiltroPartidos;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.helpers.DetallePartidos;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.pagination.SolicitudPagina;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ListarSolicitudesPartidoUseCaseTest {

    private final EscenarioSolicitudes e = new EscenarioSolicitudes();
    private final ListarSolicitudesPartidoUseCase listar = new ListarSolicitudesPartidoUseCase(
            e.partidos,
            new DetallePartidos(e.elecciones, e.revisiones));

    @Test
    void unCiudadanoSoloVeLasSuyasYElPersonalFiltraPorEstado() {
        SolicitudPagina pagina = new SolicitudPagina(0, 20);
        when(e.partidos.listar(any(), any())).thenReturn(new Pagina<>(List.of(), 0, 20, 0));

        listar.ejecutar(new ListarSolicitudesPartidoQuery(
                null, EscenarioSolicitudes.CIUDADANO, pagina));
        listar.ejecutar(new ListarSolicitudesPartidoQuery(
                EstadoSolicitud.PENDIENTE, EscenarioSolicitudes.REVISOR, pagina));

        verify(e.partidos).listar(
                new FiltroPartidos(null, null, EscenarioSolicitudes.REPRESENTANTE), pagina);
        verify(e.partidos).listar(
                new FiltroPartidos(null, EstadoSolicitud.PENDIENTE, null), pagina);
    }
}
