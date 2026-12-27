package com.luisbaquiax.padronservice.modules.padron.usecases.helpers;

import com.luisbaquiax.padronservice.modules.padron.application.port.out.IReservaMesa;
import com.luisbaquiax.padronservice.modules.padron.domain.models.Fallo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Libera el lugar de una SAGA que está COMPENSANDO. Lo usan la solicitud que falló y el proceso
 * programado.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class Compensador {

    private final IReservaMesa reservas;
    private final RegistroCompensacion registro;

    // Sin @Transactional a propósito: llama a AdminElectoralService (ADR 0004). El resultado lo
    // guarda RegistroCompensacion.
    public void liberar(UUID sagaId) {
        try {
            reservas.liberar(sagaId);
        } catch (RuntimeException ex) {
            log.warn("SAGA {}: no se pudo liberar el lugar, se reintentará: {}",
                    sagaId, ex.toString());
            registro.aplazar(sagaId, new Fallo(
                    "liberacion-fallida",
                    "No se pudo liberar el lugar."));
            return;
        }
        registro.confirmar(sagaId);
        log.info("SAGA {}: lugar liberado", sagaId);
    }
}
