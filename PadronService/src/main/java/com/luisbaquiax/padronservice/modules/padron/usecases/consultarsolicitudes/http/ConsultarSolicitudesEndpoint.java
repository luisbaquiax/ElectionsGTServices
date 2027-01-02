package com.luisbaquiax.padronservice.modules.padron.usecases.consultarsolicitudes.http;

import com.luisbaquiax.padronservice.modules.padron.usecases.consultarsolicitudes.application.ConsultarSolicitudesQuery;
import com.luisbaquiax.padronservice.modules.padron.usecases.consultarsolicitudes.application.ConsultarSolicitudesUseCase;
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

import java.util.List;

@RestController
@RequiredArgsConstructor
@Tag(name = "Padrón")
class ConsultarSolicitudesEndpoint {

    private final ConsultarSolicitudesUseCase useCase;

    @GetMapping("/api/v1/elecciones/{codigo}/empadronamiento/solicitudes")
    @PreAuthorize("hasRole('CIUDADANO')")
    @Operation(summary = "Lista las solicitudes de empadronamiento del ciudadano autenticado")
    List<ConsultarSolicitudesResponse> consultar(
            @PathVariable("codigo") String codigo,
            @Parameter(hidden = true) JwtAuthenticationToken autenticacion) {

        ConsultarSolicitudesQuery query = new ConsultarSolicitudesQuery(
                codigo,
                CiudadanoHttp.desde(autenticacion));
        return useCase.ejecutar(query).stream()
                .map(ConsultarSolicitudesHttpMapper::aResponse)
                .toList();
    }
}
