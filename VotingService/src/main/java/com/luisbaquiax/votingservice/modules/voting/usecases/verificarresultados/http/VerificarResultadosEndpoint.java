package com.luisbaquiax.votingservice.modules.voting.usecases.verificarresultados.http;

import com.luisbaquiax.votingservice.modules.shared.application.api.pagination.SolicitudPagina;
import com.luisbaquiax.votingservice.modules.voting.usecases.verificarresultados.application.VerificarResultadosQuery;
import com.luisbaquiax.votingservice.modules.voting.usecases.verificarresultados.application.VerificarResultadosUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Resultados")
class VerificarResultadosEndpoint {

    private final VerificarResultadosUseCase verificarResultados;

    @GetMapping("/api/v1/elecciones/{codigo}/resultados/verificacion")
    @PreAuthorize("hasRole('ADMINISTRADOR_ELECTORAL')")
    @Operation(summary = "Compara los votos contados con las papeletas aceptadas")
    VerificarResultadosResponse verificar(
            @PathVariable("codigo") String codigo,
            @Valid @ParameterObject SolicitudPagina solicitud) {

        VerificarResultadosQuery query = VerificarResultadosHttpMapper.aQuery(codigo, solicitud);
        return VerificarResultadosHttpMapper.aResponse(verificarResultados.ejecutar(query));
    }
}
