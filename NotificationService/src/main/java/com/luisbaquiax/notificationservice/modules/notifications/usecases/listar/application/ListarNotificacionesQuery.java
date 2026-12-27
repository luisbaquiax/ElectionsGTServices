package com.luisbaquiax.notificationservice.modules.notifications.usecases.listar.application;

import com.luisbaquiax.notificationservice.modules.notifications.domain.models.EstadoEnvio;
import com.luisbaquiax.notificationservice.modules.shared.application.api.pagination.SolicitudPagina;

/** @param estado nulo para todas */
public record ListarNotificacionesQuery(EstadoEnvio estado, SolicitudPagina pagina) {
}
