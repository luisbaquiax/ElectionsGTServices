package com.luisbaquiax.votingservice.modules.voting.usecases.consultarparticipacion.http;

import com.luisbaquiax.votingservice.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.votingservice.modules.shared.application.api.pagination.SolicitudPagina;
import com.luisbaquiax.votingservice.modules.voting.usecases.consultarparticipacion.application.ConsultarParticipacionQuery;
import com.luisbaquiax.votingservice.modules.voting.usecases.consultarparticipacion.application.ConsultarParticipacionUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Votación")
class ConsultarParticipacionEndpoint {

    private final ConsultarParticipacionUseCase consultarParticipacion;

    @GetMapping("/api/v1/elecciones/{codigo}/participacion")
    @Operation(summary = "Participación y abstención por ámbito, desde la apertura")
    @SecurityRequirements
    Pagina<ConsultarParticipacionResponse> consultar(
            @PathVariable("codigo") String codigo,
            @Valid @ParameterObject ConsultarParticipacionRequest request,
            @Valid @ParameterObject SolicitudPagina solicitud) {

        ConsultarParticipacionQuery query = ConsultarParticipacionHttpMapper.aQuery(
                codigo,
                request,
                solicitud);
        return consultarParticipacion.ejecutar(query)
                .convertir(ConsultarParticipacionHttpMapper::aResponse);
    }
}
