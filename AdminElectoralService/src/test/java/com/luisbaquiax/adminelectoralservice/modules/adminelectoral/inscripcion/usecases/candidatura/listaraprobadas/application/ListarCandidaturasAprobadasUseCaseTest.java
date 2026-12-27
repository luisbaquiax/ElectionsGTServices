package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.listaraprobadas.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.Cargo;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.port.out.FiltroCandidaturas;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.EscenarioCandidaturas;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.pagination.SolicitudPagina;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ListarCandidaturasAprobadasUseCaseTest {

    private final EscenarioCandidaturas c = new EscenarioCandidaturas();

    @Test
    void soloListaAprobadasConSusFiltros() {
        SolicitudPagina pagina = new SolicitudPagina(0, 20);
        when(c.candidaturas.listar(any(), any())).thenReturn(new Pagina<>(List.of(), 0, 20, 0));

        new ListarCandidaturasAprobadasUseCase(c.e.elecciones, c.candidaturas, c.detalle)
                .ejecutar(new ListarCandidaturasAprobadasQuery(
                        "E-1", Cargo.ALCALDIA, "0101", pagina));

        verify(c.candidaturas).listar(new FiltroCandidaturas(
                1L, EstadoSolicitud.APROBADO, null, Cargo.ALCALDIA, "0101"), pagina);
    }
}
