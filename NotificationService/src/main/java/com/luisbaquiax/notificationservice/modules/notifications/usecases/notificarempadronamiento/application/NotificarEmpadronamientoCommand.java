package com.luisbaquiax.notificationservice.modules.notifications.usecases.notificarempadronamiento.application;

import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Origen;

import java.time.Instant;

public record NotificarEmpadronamientoCommand(
        Origen origen,
        long empadronamientoId,
        String ciudadano,
        String eleccion,
        String centro,
        String direccion,
        String mesa,
        Instant registradoEn) {

    @Override
    public String toString() {
        return "NotificarEmpadronamientoCommand[empadronamientoId=" + empadronamientoId + "]";
    }
}
