package com.luisbaquiax.padronservice.modules.padron.usecases.recuperarsagas.application;

import com.luisbaquiax.electionsgt.eventos.contexto.ContextoTraza;
import com.luisbaquiax.padronservice.modules.padron.domain.models.EjecucionSaga;
import com.luisbaquiax.padronservice.modules.padron.domain.services.PoliticaRecuperacion;
import com.luisbaquiax.padronservice.modules.padron.usecases.helpers.Compensador;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Retoma las SAGA interrumpidas y repite las compensaciones pendientes. Lo ejecuta un proceso
 * programado.
 */
@Service
@RequiredArgsConstructor
public class RecuperarSagasUseCase {

    private final RecuperarSagasTransaccion transaccion;
    private final Compensador compensador;
    private final PoliticaRecuperacion politica;

    // Sin @Transactional a propósito: liberar llama a AdminElectoralService (ADR 0004).
    public void ejecutar() {
        for (int i = 0; i < politica.lote(); i++) {
            Optional<EjecucionSaga> siguiente = transaccion.tomarSiguiente();
            if (siguiente.isEmpty())
                return;
            if (siguiente.get().estaCompensando())
                liberar(siguiente.get());
        }
    }

    /** Los logs y la llamada conservan la traza de la solicitud original. */
    private void liberar(EjecucionSaga saga) {
        ContextoTraza.fijar(saga.trazaId());
        try {
            compensador.liberar(saga.id());
        } finally {
            ContextoTraza.limpiar();
        }
    }
}
