package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.listarsolicitudes.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.infrastructure.http.SolicitanteHttp;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.listarsolicitudes.application.ListarSolicitudesCandidaturaUseCase;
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
@Tag(name = "Candidaturas")
class ListarSolicitudesCandidaturaEndpoint {

    private final ListarSolicitudesCandidaturaUseCase useCase;

    @GetMapping("/api/v1/solicitudes/candidaturas")
    @Operation(summary = "Lista candidaturas en cualquier estado; un ciudadano recibe las suyas")
    Pagina<ListarSolicitudesCandidaturaResponse> listar(
            @Valid @ParameterObject ListarSolicitudesCandidaturaRequest request,
            @Valid @ParameterObject SolicitudPagina pagina,
            @Parameter(hidden = true) JwtAuthenticationToken autenticacion) {
        return useCase.ejecutar(ListarSolicitudesCandidaturaHttpMapper.aQuery(
                        request,
                        SolicitanteHttp.desde(autenticacion),
                        pagina))
                .convertir(ListarSolicitudesCandidaturaHttpMapper::aResponse);
    }
}
