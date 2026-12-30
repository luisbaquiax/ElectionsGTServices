package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.revisar.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.infrastructure.http.SolicitanteHttp;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.revisar.application.RevisarCandidaturaResult;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.revisar.application.RevisarCandidaturaUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Candidaturas")
class RevisarCandidaturaEndpoint {

    private final RevisarCandidaturaUseCase useCase;

    @PostMapping("/api/v1/candidaturas/{id}/revisiones")
    @PreAuthorize("hasRole('REVISOR_ELECTORAL')")
    @Operation(summary = "Aprueba, observa o rechaza una candidatura pendiente")
    RevisarCandidaturaResponse revisar(
            @PathVariable("id") long id,
            @Valid @RequestBody RevisarCandidaturaRequest request,
            @Parameter(hidden = true) JwtAuthenticationToken autenticacion) {
        RevisarCandidaturaResult result = useCase.ejecutar(RevisarCandidaturaHttpMapper.aCommand(
                id,
                request,
                SolicitanteHttp.desde(autenticacion)));
        return RevisarCandidaturaHttpMapper.aResponse(result);
    }
}
