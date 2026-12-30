package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.consultar.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.infrastructure.http.SolicitanteHttp;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.consultar.application.ConsultarCandidaturaQuery;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.consultar.application.ConsultarCandidaturaResult;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.consultar.application.ConsultarCandidaturaUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Candidaturas")
class ConsultarCandidaturaEndpoint {

    private final ConsultarCandidaturaUseCase useCase;

    @GetMapping("/api/v1/candidaturas/{id}")
    @Operation(summary = "Consulta una candidatura y su historial")
    ConsultarCandidaturaResponse consultar(
            @PathVariable("id") long id,
            @Parameter(hidden = true) JwtAuthenticationToken autenticacion) {
        ConsultarCandidaturaResult result = useCase.ejecutar(
                new ConsultarCandidaturaQuery(id, SolicitanteHttp.desde(autenticacion)));
        return ConsultarCandidaturaHttpMapper.aResponse(result);
    }
}
