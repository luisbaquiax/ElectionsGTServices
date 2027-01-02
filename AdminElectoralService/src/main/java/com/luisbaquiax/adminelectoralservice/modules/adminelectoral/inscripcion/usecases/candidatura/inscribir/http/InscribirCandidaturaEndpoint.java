package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.inscribir.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.infrastructure.http.SolicitanteHttp;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.inscribir.application.InscribirCandidaturaResult;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.inscribir.application.InscribirCandidaturaUseCase;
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
@Tag(name = "Candidaturas")
class InscribirCandidaturaEndpoint {

    private final InscribirCandidaturaUseCase useCase;

    @PostMapping(
            path = "/api/v1/elecciones/{codigo}/candidaturas",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('CIUDADANO')")
    @Operation(summary = "Inscribe una candidatura del partido que representa")
    InscribirCandidaturaResponse inscribir(
            @PathVariable("codigo") String codigo,
            @Valid @ModelAttribute InscribirCandidaturaRequest request,
            @Parameter(hidden = true) JwtAuthenticationToken autenticacion) {
        InscribirCandidaturaResult result = useCase.ejecutar(
                InscribirCandidaturaHttpMapper.aCommand(
                        codigo,
                        request,
                        SolicitanteHttp.desde(autenticacion)));
        return InscribirCandidaturaHttpMapper.aResponse(result);
    }
}
