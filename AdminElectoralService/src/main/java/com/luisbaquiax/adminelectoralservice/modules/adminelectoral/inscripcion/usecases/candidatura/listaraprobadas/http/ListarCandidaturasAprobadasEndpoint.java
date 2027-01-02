package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.listaraprobadas.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.listaraprobadas.application.ListarCandidaturasAprobadasUseCase;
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
@Tag(name = "Candidaturas")
class ListarCandidaturasAprobadasEndpoint {

    private final ListarCandidaturasAprobadasUseCase useCase;

    @GetMapping("/api/v1/elecciones/{codigo}/candidaturas")
    @SecurityRequirements
    @Operation(summary = "Lista las candidaturas aprobadas")
    Pagina<ListarCandidaturasAprobadasResponse> listar(
            @PathVariable("codigo") String codigo,
            @Valid @ParameterObject ListarCandidaturasAprobadasRequest request,
            @Valid @ParameterObject SolicitudPagina pagina) {
        return useCase.ejecutar(ListarCandidaturasAprobadasHttpMapper.aQuery(
                        codigo,
                        request,
                        pagina))
                .convertir(ListarCandidaturasAprobadasHttpMapper::aResponse);
    }
}
