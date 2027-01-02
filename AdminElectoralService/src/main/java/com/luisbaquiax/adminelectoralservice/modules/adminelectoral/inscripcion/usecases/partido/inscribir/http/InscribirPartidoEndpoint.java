package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.inscribir.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.infrastructure.http.SolicitanteHttp;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.inscribir.application.InscribirPartidoResult;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.inscribir.application.InscribirPartidoUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Solo traduce HTTP y delega en el caso de uso. */
@RestController
@RequiredArgsConstructor
@Tag(name = "Partidos")
class InscribirPartidoEndpoint {

    private final InscribirPartidoUseCase useCase;

    @PostMapping(
            path = "/api/v1/elecciones/{codigo}/partidos",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('CIUDADANO')")
    @Operation(summary = "Inscribe un partido; quien lo inscribe es su representante")
    InscribirPartidoResponse inscribir(
            @PathVariable("codigo") String codigo,
            @Valid @ModelAttribute InscribirPartidoRequest request,
            @Parameter(hidden = true) JwtAuthenticationToken autenticacion) {
        InscribirPartidoResult result = useCase.ejecutar(InscribirPartidoHttpMapper.aCommand(
                codigo,
                request,
                SolicitanteHttp.desde(autenticacion)));
        return InscribirPartidoHttpMapper.aResponse(result);
    }
}
