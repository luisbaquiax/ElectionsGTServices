package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.corregir.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.infrastructure.http.SolicitanteHttp;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.corregir.application.CorregirPartidoResult;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.corregir.application.CorregirPartidoUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RestController;

/** Solo traduce HTTP y delega en el caso de uso. */
@RestController
@RequiredArgsConstructor
@Tag(name = "Partidos")
class CorregirPartidoEndpoint {

    private final CorregirPartidoUseCase useCase;

    @PutMapping(
            path = "/api/v1/partidos/{id}",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('CIUDADANO')")
    @Operation(summary = "Corrige y reenvía un partido observado")
    CorregirPartidoResponse corregir(
            @PathVariable("id") long id,
            @Valid @ModelAttribute CorregirPartidoRequest request,
            @Parameter(hidden = true) JwtAuthenticationToken autenticacion) {
        CorregirPartidoResult result = useCase.ejecutar(CorregirPartidoHttpMapper.aCommand(
                id,
                request,
                SolicitanteHttp.desde(autenticacion)));
        return CorregirPartidoHttpMapper.aResponse(result);
    }
}
