package com.luisbaquiax.notificationservice.modules.notifications.infrastructure.scheduling;

import com.luisbaquiax.notificationservice.modules.notifications.usecases.enviarpendientes.application.EnviarPendientesUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** También retoma lo que quedó pendiente si el servicio se detuvo. */
@Component
@RequiredArgsConstructor
class EnvioProgramado {

    private final EnviarPendientesUseCase enviarPendientes;

    @Scheduled(fixedDelayString = "${app.notificaciones.intervalo}")
    void enviar() {
        enviarPendientes.ejecutar();
    }
}
