package com.luisbaquiax.padronservice.modules.padron.usecases.recuperarsagas.application;

import com.luisbaquiax.padronservice.modules.padron.application.port.out.ISagaRepository;
import com.luisbaquiax.padronservice.modules.padron.domain.models.EjecucionSaga;
import com.luisbaquiax.padronservice.modules.padron.domain.services.PoliticaRecuperacion;
import com.luisbaquiax.padronservice.modules.shared.HoraReal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
class RecuperarSagasTransaccion {

    private final ISagaRepository sagas;
    private final PoliticaRecuperacion politica;
    private final HoraReal hora;

    /**
     * Decide si la siguiente SAGA vencida falla o se compensa. Al confirmar, otra instancia ya no
     * la toma mientras dure el margen.
     */
    @Transactional
    public Optional<EjecucionSaga> tomarSiguiente() {
        Instant ahora = hora.ahora();
        return sagas.bloquearSiguiente(ahora).map(saga -> {
            log.info("SAGA {}: se retoma, estado {}, paso {}",
                    saga.id(), saga.estado(), saga.paso());
            return sagas.guardar(saga.retomar(politica, ahora));
        });
    }
}
