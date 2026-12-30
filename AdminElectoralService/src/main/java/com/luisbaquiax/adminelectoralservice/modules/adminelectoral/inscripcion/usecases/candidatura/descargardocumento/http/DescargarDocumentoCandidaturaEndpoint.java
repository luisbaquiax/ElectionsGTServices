package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.descargardocumento.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.infrastructure.http.SolicitanteHttp;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.descargardocumento.application.DescargarDocumentoCandidaturaQuery;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.descargardocumento.application.DescargarDocumentoCandidaturaResult;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.descargardocumento.application.DescargarDocumentoCandidaturaUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Candidaturas")
class DescargarDocumentoCandidaturaEndpoint {

    private final DescargarDocumentoCandidaturaUseCase useCase;

    @GetMapping("/api/v1/candidaturas/{id}/documento")
    @Operation(summary = "Descarga el documento legal")
    ResponseEntity<byte[]> descargar(
            @PathVariable("id") long id,
            @Parameter(hidden = true) JwtAuthenticationToken autenticacion) {
        DescargarDocumentoCandidaturaResult result = useCase.ejecutar(
                new DescargarDocumentoCandidaturaQuery(id, SolicitanteHttp.desde(autenticacion)));
        return DescargarDocumentoCandidaturaHttpMapper.aResponse(result);
    }
}
