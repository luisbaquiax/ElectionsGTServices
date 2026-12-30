package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.descargardocumento.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.infrastructure.http.SolicitanteHttp;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.descargardocumento.application.DescargarDocumentoPartidoQuery;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.descargardocumento.application.DescargarDocumentoPartidoResult;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.descargardocumento.application.DescargarDocumentoPartidoUseCase;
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
@Tag(name = "Partidos")
class DescargarDocumentoPartidoEndpoint {

    private final DescargarDocumentoPartidoUseCase useCase;

    @GetMapping("/api/v1/partidos/{id}/documento")
    @Operation(summary = "Descarga la documentación del partido")
    ResponseEntity<byte[]> descargar(
            @PathVariable("id") long id,
            @Parameter(hidden = true) JwtAuthenticationToken autenticacion) {
        DescargarDocumentoPartidoResult result = useCase.ejecutar(
                new DescargarDocumentoPartidoQuery(id, SolicitanteHttp.desde(autenticacion)));
        return DescargarDocumentoPartidoHttpMapper.aResponse(result);
    }
}
