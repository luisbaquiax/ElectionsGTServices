package com.luisbaquiax.padronservice.modules.padron.usecases.consultar.http;

import com.luisbaquiax.padronservice.modules.padron.usecases.consultar.application.ConsultarEmpadronamientoQuery;
import com.luisbaquiax.padronservice.modules.padron.usecases.consultar.application.ConsultarEmpadronamientoResult;
import com.luisbaquiax.padronservice.modules.padron.usecases.consultar.application.ConsultarEmpadronamientoUseCase;
import com.luisbaquiax.padronservice.modules.padron.usecases.helpers.CiudadanoHttp;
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
@Tag(name = "Padrón")
class ConsultarEmpadronamientoEndpoint {

    private final ConsultarEmpadronamientoUseCase useCase;

    @GetMapping("/api/v1/elecciones/{codigo}/empadronamiento")
    @PreAuthorize("hasRole('CIUDADANO')")
    @Operation(summary = "Consulta el centro y la mesa asignados al ciudadano autenticado")
    ConsultarEmpadronamientoResponse consultar(
            @PathVariable("codigo") String codigo,
            @Parameter(hidden = true) JwtAuthenticationToken autenticacion) {

        ConsultarEmpadronamientoResult result = useCase.ejecutar(new ConsultarEmpadronamientoQuery(
                codigo,
                CiudadanoHttp.desde(autenticacion)));
        return ConsultarEmpadronamientoHttpMapper.aResponse(result);
    }
}
