package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.descargarfotografia.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.infrastructure.http.SolicitanteHttp;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.descargarfotografia.application.DescargarFotografiaQuery;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.descargarfotografia.application.DescargarFotografiaResult;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.descargarfotografia.application.DescargarFotografiaUseCase;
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
class DescargarFotografiaEndpoint {

    private final DescargarFotografiaUseCase useCase;

    @GetMapping("/api/v1/candidaturas/{id}/fotografia")
    @Operation(summary = "Descarga la fotografía, aunque la candidatura no esté aprobada")
    ResponseEntity<byte[]> descargar(
            @PathVariable("id") long id,
            @Parameter(hidden = true) JwtAuthenticationToken autenticacion) {
        DescargarFotografiaResult result = useCase.ejecutar(
                new DescargarFotografiaQuery(id, SolicitanteHttp.desde(autenticacion)));
        return DescargarFotografiaHttpMapper.aResponse(result);
    }
}
