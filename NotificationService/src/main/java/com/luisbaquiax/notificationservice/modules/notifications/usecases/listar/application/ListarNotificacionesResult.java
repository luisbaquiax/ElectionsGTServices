package com.luisbaquiax.notificationservice.modules.notifications.usecases.listar.application;

import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Envio;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.EstadoEnvio;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Notificacion;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.TipoNotificacion;

import java.time.Instant;

/** Una notificación y el estado de su envío. No incluye el contenido del mensaje. */
public record ListarNotificacionesResult(
        long id,
        String destinatario,
        TipoNotificacion tramite,
        long referenciaId,
        String estadoTramite,
        String motivo,
        EstadoEnvio estado,
        int intentos,
        Instant ultimoIntentoEn,
        Instant proximoIntentoEn,
        String ultimoError,
        Instant creadaEn,
        Instant enviadaEn) {

    static ListarNotificacionesResult desde(Notificacion notificacion) {
        Envio envio = notificacion.envio();
        return new ListarNotificacionesResult(
                notificacion.id(),
                notificacion.destinatario().correo(),
                notificacion.tramite(),
                notificacion.referenciaId(),
                notificacion.estadoTramite(),
                notificacion.motivo(),
                envio.estado(),
                envio.intentos(),
                envio.ultimoIntentoEn(),
                envio.proximoIntentoEn(),
                envio.ultimoError(),
                notificacion.creadaEn(),
                envio.enviadaEn());
    }
}
