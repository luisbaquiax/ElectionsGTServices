package com.luisbaquiax.notificationservice.modules.notifications.usecases.notificarrevision.application;

import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Origen;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.TipoNotificacion;

import java.time.Instant;

/**
 * @param tramite PARTIDO o CANDIDATURA
 * @param motivo  nulo si el revisor no lo indicó
 */
public record NotificarRevisionCommand(
        Origen origen,
        TipoNotificacion tramite,
        long solicitudId,
        String nombre,
        String representante,
        String estado,
        String motivo,
        Instant revisadaEn) {

    @Override
    public String toString() {
        return "NotificarRevisionCommand[tramite=" + tramite
                + ", solicitudId=" + solicitudId + "]";
    }
}
