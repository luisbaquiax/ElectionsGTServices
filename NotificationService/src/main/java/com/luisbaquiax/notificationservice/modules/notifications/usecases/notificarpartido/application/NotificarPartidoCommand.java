package com.luisbaquiax.notificationservice.modules.notifications.usecases.notificarpartido.application;

import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Origen;

import java.time.Instant;

/** @param anterior nulo si la solicitud es nueva */
public record NotificarPartidoCommand(
        Origen origen,
        long partidoId,
        String nombre,
        String siglas,
        String representante,
        String anterior,
        Instant enviadoEn) {

    @Override
    public String toString() {
        return "NotificarPartidoCommand[partidoId=" + partidoId + "]";
    }
}
