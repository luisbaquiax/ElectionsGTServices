package com.luisbaquiax.notificationservice.modules.notifications.usecases.reintentar.http;

import com.luisbaquiax.notificationservice.modules.notifications.usecases.reintentar.application.ReintentarNotificacionResult;
import com.luisbaquiax.notificationservice.modules.shared.HoraGuatemala;

import java.time.Instant;
import java.time.OffsetDateTime;

/** Traduce el resultado a la respuesta HTTP. */
final class ReintentarNotificacionHttpMapper {

    private ReintentarNotificacionHttpMapper() {
    }

    static ReintentarNotificacionResponse aResponse(ReintentarNotificacionResult result) {
        return new ReintentarNotificacionResponse(
                result.id(),
                result.destinatario(),
                result.tramite(),
                result.referenciaId(),
                result.estadoTramite(),
                result.motivo(),
                result.estado(),
                result.intentos(),
                hora(result.ultimoIntentoEn()),
                hora(result.proximoIntentoEn()),
                result.ultimoError(),
                hora(result.creadaEn()),
                hora(result.enviadaEn()));
    }

    private static OffsetDateTime hora(Instant instante) {
        return instante == null ? null : HoraGuatemala.desde(instante);
    }
}
