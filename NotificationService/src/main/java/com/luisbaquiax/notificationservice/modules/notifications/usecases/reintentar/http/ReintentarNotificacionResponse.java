package com.luisbaquiax.notificationservice.modules.notifications.usecases.reintentar.http;

import com.luisbaquiax.notificationservice.modules.notifications.domain.models.EstadoEnvio;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.TipoNotificacion;

import java.time.OffsetDateTime;

/**
 * No incluye el contenido del mensaje. Fechas en hora de Guatemala.
 *
 * @param destinatario nulo mientras no se obtenga su correo de Users
 */
record ReintentarNotificacionResponse(
        long id,
        String destinatario,
        TipoNotificacion tramite,
        long referenciaId,
        String estadoTramite,
        String motivo,
        EstadoEnvio estado,
        int intentos,
        OffsetDateTime ultimoIntentoEn,
        OffsetDateTime proximoIntentoEn,
        String ultimoError,
        OffsetDateTime creadaEn,
        OffsetDateTime enviadaEn) {
}
