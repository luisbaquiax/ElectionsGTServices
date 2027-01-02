package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.consultar.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.infrastructure.http.SolicitanteHttp;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.consultar.application.ConsultarPartidoQuery;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.consultar.application.ConsultarPartidoResult;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.consultar.application.ConsultarPartidoUseCase;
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
@Tag(name = "Partidos")
class ConsultarPartidoEndpoint {

    private final ConsultarPartidoUseCase useCase;

    @GetMapping("/api/v1/partidos/{id}")
    @Operation(summary = "Consulta un partido y su historial")
    ConsultarPartidoResponse consultar(
            @PathVariable("id") long id,
            @Parameter(hidden = true) JwtAuthenticationToken autenticacion) {
        ConsultarPartidoResult result = useCase.ejecutar(
                new ConsultarPartidoQuery(id, SolicitanteHttp.desde(autenticacion)));
        return ConsultarPartidoHttpMapper.aResponse(result);
    }
}
