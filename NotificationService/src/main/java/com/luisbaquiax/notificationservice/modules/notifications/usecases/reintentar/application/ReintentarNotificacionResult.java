package com.luisbaquiax.notificationservice.modules.notifications.usecases.reintentar.application;

import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Envio;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.EstadoEnvio;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Notificacion;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.TipoNotificacion;

import java.time.Instant;

/** La notificación ya devuelta a la cola, sin el contenido del mensaje. */
public record ReintentarNotificacionResult(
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

    static ReintentarNotificacionResult desde(Notificacion notificacion) {
        Envio envio = notificacion.envio();
        return new ReintentarNotificacionResult(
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
