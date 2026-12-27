package com.luisbaquiax.padronservice.modules.padron.infrastructure.scheduling;

import com.luisbaquiax.padronservice.modules.padron.usecases.recuperarsagas.application.RecuperarSagasUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** También retoma lo que quedó a medias si el servicio se detuvo. */
@Component
@RequiredArgsConstructor
class RecuperacionProgramada {

    private final RecuperarSagasUseCase recuperarSagas;

    @Scheduled(fixedDelayString = "${app.saga.intervalo}")
    void recuperar() {
        recuperarSagas.ejecutar();
    }
}
