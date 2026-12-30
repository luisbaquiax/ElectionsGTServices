package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.listaraprobados.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.listaraprobados.application.ListarPartidosAprobadosQuery;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.listaraprobados.application.ListarPartidosAprobadosUseCase;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.pagination.SolicitudPagina;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Partidos")
class ListarPartidosAprobadosEndpoint {

    private final ListarPartidosAprobadosUseCase useCase;

    @GetMapping("/api/v1/elecciones/{codigo}/partidos")
    @SecurityRequirements
    @Operation(summary = "Lista los partidos aprobados")
    Pagina<ListarPartidosAprobadosResponse> listar(
            @PathVariable("codigo") String codigo,
            @Valid @ParameterObject SolicitudPagina pagina) {
        return useCase.ejecutar(new ListarPartidosAprobadosQuery(codigo, pagina))
                .convertir(ListarPartidosAprobadosHttpMapper::aResponse);
    }
}
