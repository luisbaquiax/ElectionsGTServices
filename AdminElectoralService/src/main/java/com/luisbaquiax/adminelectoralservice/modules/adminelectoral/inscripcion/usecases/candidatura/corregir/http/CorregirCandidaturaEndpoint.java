package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.corregir.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.infrastructure.http.SolicitanteHttp;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.corregir.application.CorregirCandidaturaResult;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.corregir.application.CorregirCandidaturaUseCase;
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
@Tag(name = "Candidaturas")
class CorregirCandidaturaEndpoint {

    private final CorregirCandidaturaUseCase useCase;

    @PutMapping(
            path = "/api/v1/candidaturas/{id}",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('CIUDADANO')")
    @Operation(summary = "Corrige y reenvía una candidatura observada")
    CorregirCandidaturaResponse corregir(
            @PathVariable("id") long id,
            @Valid @ModelAttribute CorregirCandidaturaRequest request,
            @Parameter(hidden = true) JwtAuthenticationToken autenticacion) {
        CorregirCandidaturaResult result = useCase.ejecutar(CorregirCandidaturaHttpMapper.aCommand(
                id,
                request,
                SolicitanteHttp.desde(autenticacion)));
        return CorregirCandidaturaHttpMapper.aResponse(result);
    }
}
