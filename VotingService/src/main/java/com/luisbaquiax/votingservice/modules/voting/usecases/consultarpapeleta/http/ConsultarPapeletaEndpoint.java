package com.luisbaquiax.votingservice.modules.voting.usecases.consultarpapeleta.http;

import com.luisbaquiax.votingservice.modules.voting.usecases.consultarpapeleta.application.ConsultarPapeletaQuery;
import com.luisbaquiax.votingservice.modules.voting.usecases.consultarpapeleta.application.ConsultarPapeletaUseCase;
import com.luisbaquiax.votingservice.modules.voting.usecases.helpers.http.CiudadanoHttp;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Votación")
class ConsultarPapeletaEndpoint {

    private final ConsultarPapeletaUseCase consultarPapeleta;

    @GetMapping("/api/v1/elecciones/{codigo}/papeleta")
    @PreAuthorize("hasRole('CIUDADANO')")
    @Operation(summary = "Consulta las opciones del ciudadano autenticado")
    ConsultarPapeletaResponse consultar(
            @PathVariable("codigo") String codigo,
            @Parameter(hidden = true) JwtAuthenticationToken autenticacion) {

        ConsultarPapeletaQuery query = ConsultarPapeletaHttpMapper.aQuery(
                codigo,
                CiudadanoHttp.desde(autenticacion));
        return ConsultarPapeletaHttpMapper.aResponse(consultarPapeleta.ejecutar(query));
    }
}
