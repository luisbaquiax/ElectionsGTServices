package com.luisbaquiax.notificationservice.modules.notifications.usecases.reintentar.http;

import com.luisbaquiax.notificationservice.modules.notifications.usecases.reintentar.application.ReintentarNotificacionCommand;
import com.luisbaquiax.notificationservice.modules.notifications.usecases.reintentar.application.ReintentarNotificacionResult;
import com.luisbaquiax.notificationservice.modules.notifications.usecases.reintentar.application.ReintentarNotificacionUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Notificaciones")
class ReintentarNotificacionEndpoint {

    private final ReintentarNotificacionUseCase useCase;

    @PostMapping("/api/v1/notificaciones/{id}/reintentos")
    @ResponseStatus(HttpStatus.ACCEPTED)
    @PreAuthorize("hasRole('ADMINISTRADOR_ELECTORAL')")
    @Operation(summary = "Vuelve a enviar una notificación FALLIDA")
    ReintentarNotificacionResponse reintentar(@PathVariable("id") long id) {
        ReintentarNotificacionResult result =
                useCase.ejecutar(new ReintentarNotificacionCommand(id));
        return ReintentarNotificacionHttpMapper.aResponse(result);
    }
}
