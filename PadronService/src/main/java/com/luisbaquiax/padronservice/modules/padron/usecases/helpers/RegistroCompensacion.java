package com.luisbaquiax.padronservice.modules.padron.usecases.helpers;

import com.luisbaquiax.padronservice.modules.padron.application.port.out.ISagaRepository;
import com.luisbaquiax.padronservice.modules.padron.domain.models.EjecucionSaga;
import com.luisbaquiax.padronservice.modules.padron.domain.models.Fallo;
import com.luisbaquiax.padronservice.modules.padron.domain.services.PoliticaRecuperacion;
import com.luisbaquiax.padronservice.modules.shared.HoraReal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/** Guarda el resultado de liberar el lugar. Otra instancia pudo confirmarlo antes. */
@Component
@RequiredArgsConstructor
public class RegistroCompensacion {

    private final ISagaRepository sagas;
    private final PoliticaRecuperacion politica;
    private final HoraReal hora;

    @Transactional
    public void confirmar(UUID sagaId) {
        sagas.bloquear(sagaId)
                .filter(EjecucionSaga::estaCompensando)
                .map(saga -> saga.confirmarLiberacion(hora.ahora()))
                .ifPresent(sagas::guardar);
    }

    @Transactional
    public void aplazar(UUID sagaId, Fallo motivo) {
        sagas.bloquear(sagaId)
                .filter(EjecucionSaga::estaCompensando)
                .map(saga -> saga.aplazarLiberacion(motivo, politica, hora.ahora()))
                .ifPresent(sagas::guardar);
    }
}
