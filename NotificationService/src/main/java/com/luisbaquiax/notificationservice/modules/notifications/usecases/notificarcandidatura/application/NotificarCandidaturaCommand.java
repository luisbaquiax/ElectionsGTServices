package com.luisbaquiax.notificationservice.modules.notifications.usecases.notificarcandidatura.application;

import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Origen;

import java.time.Instant;

/**
 * @param municipio nulo para la presidencia
 * @param anterior  nulo si la solicitud es nueva
 */
public record NotificarCandidaturaCommand(
        Origen origen,
        long candidaturaId,
        String nombre,
        String cargo,
        String municipio,
        String representante,
        String anterior,
        Instant enviadaEn) {

    @Override
    public String toString() {
        return "NotificarCandidaturaCommand[candidaturaId=" + candidaturaId + "]";
    }
}
