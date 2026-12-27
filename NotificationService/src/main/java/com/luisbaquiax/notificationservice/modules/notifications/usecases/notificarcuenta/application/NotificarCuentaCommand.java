package com.luisbaquiax.notificationservice.modules.notifications.usecases.notificarcuenta.application;

import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Origen;

import java.time.Instant;

public record NotificarCuentaCommand(
        Origen origen,
        long usuarioId,
        String correo,
        Instant registradaEn) {

    @Override
    public String toString() {
        return "NotificarCuentaCommand[usuarioId=" + usuarioId + "]";
    }
}
