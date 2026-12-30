package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.listarsolicitudes.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.infrastructure.http.SolicitanteHttp;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.listarsolicitudes.application.ListarSolicitudesPartidoUseCase;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.pagination.SolicitudPagina;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Partidos")
class ListarSolicitudesPartidoEndpoint {

    private final ListarSolicitudesPartidoUseCase useCase;

    @GetMapping("/api/v1/solicitudes/partidos")
    @Operation(summary = "Lista partidos en cualquier estado; un ciudadano recibe los suyos")
    Pagina<ListarSolicitudesPartidoResponse> listar(
            @Valid @ParameterObject ListarSolicitudesPartidoRequest request,
            @Valid @ParameterObject SolicitudPagina pagina,
            @Parameter(hidden = true) JwtAuthenticationToken autenticacion) {
        return useCase.ejecutar(ListarSolicitudesPartidoHttpMapper.aQuery(
                        request,
                        SolicitanteHttp.desde(autenticacion),
                        pagina))
                .convertir(ListarSolicitudesPartidoHttpMapper::aResponse);
    }
}
