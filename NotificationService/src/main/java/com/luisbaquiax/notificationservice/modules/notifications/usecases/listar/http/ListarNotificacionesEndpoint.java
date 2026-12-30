package com.luisbaquiax.notificationservice.modules.notifications.usecases.listar.http;

import com.luisbaquiax.notificationservice.modules.notifications.usecases.listar.application.ListarNotificacionesUseCase;
import com.luisbaquiax.notificationservice.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.notificationservice.modules.shared.application.api.pagination.SolicitudPagina;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Notificaciones")
class ListarNotificacionesEndpoint {

    private final ListarNotificacionesUseCase useCase;

    @GetMapping("/api/v1/notificaciones")
    @PreAuthorize("hasRole('ADMINISTRADOR_ELECTORAL')")
    @Operation(summary = "Lista las notificaciones y el estado de su envío")
    Pagina<ListarNotificacionesResponse> listar(
            @Valid @ParameterObject ListarNotificacionesRequest request,
            @Valid @ParameterObject SolicitudPagina pagina) {

        return useCase.ejecutar(ListarNotificacionesHttpMapper.aQuery(request, pagina))
                .convertir(ListarNotificacionesHttpMapper::aResponse);
    }
}
