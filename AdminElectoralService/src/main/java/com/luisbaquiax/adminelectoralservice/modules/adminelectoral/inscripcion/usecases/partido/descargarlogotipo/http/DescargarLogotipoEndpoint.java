package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.descargarlogotipo.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.infrastructure.http.SolicitanteHttp;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.descargarlogotipo.application.DescargarLogotipoQuery;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.descargarlogotipo.application.DescargarLogotipoResult;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.descargarlogotipo.application.DescargarLogotipoUseCase;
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
class DescargarLogotipoEndpoint {

    private final DescargarLogotipoUseCase useCase;

    @GetMapping("/api/v1/partidos/{id}/logotipo")
    @Operation(summary = "Descarga el logotipo, aunque el partido no esté aprobado")
    ResponseEntity<byte[]> descargar(
            @PathVariable("id") long id,
            @Parameter(hidden = true) JwtAuthenticationToken autenticacion) {
        DescargarLogotipoResult result = useCase.ejecutar(
                new DescargarLogotipoQuery(id, SolicitanteHttp.desde(autenticacion)));
        return DescargarLogotipoHttpMapper.aResponse(result);
    }
}
