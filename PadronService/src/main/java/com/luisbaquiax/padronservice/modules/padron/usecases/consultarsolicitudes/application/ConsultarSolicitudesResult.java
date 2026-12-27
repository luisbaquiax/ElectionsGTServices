package com.luisbaquiax.padronservice.modules.padron.usecases.consultarsolicitudes.application;

import com.luisbaquiax.padronservice.modules.padron.domain.models.EjecucionSaga;
import com.luisbaquiax.padronservice.modules.padron.domain.models.Fallo;

import java.time.Instant;
import java.util.UUID;

/** @param codigo código del fallo; nulo si no ha fallado */
public record ConsultarSolicitudesResult(
        UUID id,
        String estado,
        String paso,
        String codigo,
        String motivo,
        Instant iniciadaEn,
        Instant finalizadaEn) {

    static ConsultarSolicitudesResult desde(EjecucionSaga saga) {
        Fallo fallo = saga.fallo();
        return new ConsultarSolicitudesResult(
                saga.id(),
                saga.estado().name(),
                saga.paso().name(),
                fallo == null ? null : fallo.codigo(),
                fallo == null ? null : fallo.motivo(),
                saga.iniciadaEn(),
                saga.finalizadaEn());
    }
}
