package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.revisar.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.infrastructure.http.SolicitanteHttp;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.revisar.application.RevisarPartidoResult;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.revisar.application.RevisarPartidoUseCase;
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
@Tag(name = "Partidos")
class RevisarPartidoEndpoint {

    private final RevisarPartidoUseCase useCase;

    @PostMapping("/api/v1/partidos/{id}/revisiones")
    @PreAuthorize("hasRole('REVISOR_ELECTORAL')")
    @Operation(summary = "Aprueba, observa o rechaza un partido pendiente")
    RevisarPartidoResponse revisar(
            @PathVariable("id") long id,
            @Valid @RequestBody RevisarPartidoRequest request,
            @Parameter(hidden = true) JwtAuthenticationToken autenticacion) {
        RevisarPartidoResult result = useCase.ejecutar(RevisarPartidoHttpMapper.aCommand(
                id,
                request,
                SolicitanteHttp.desde(autenticacion)));
        return RevisarPartidoHttpMapper.aResponse(result);
    }
}
