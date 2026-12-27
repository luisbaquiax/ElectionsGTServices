package com.luisbaquiax.notificationservice.modules.notifications.usecases.listar.http;

import jakarta.validation.constraints.Pattern;

/** Sin estado, lista todas. */
record ListarNotificacionesRequest(
        @Pattern(
                regexp = "PENDIENTE|ENVIADA|FALLIDA",
                message = "Use PENDIENTE, ENVIADA o FALLIDA.")
        String estado) {
}
