package com.luisbaquiax.padronservice.modules.padron.usecases.empadronar.http;

import java.time.OffsetDateTime;

/** El centro y la mesa asignados. La fecha va en hora de Guatemala. */
record EmpadronarResponse(
        String municipio,
        String centro,
        String nombreCentro,
        String direccion,
        String mesa,
        OffsetDateTime registradoEn) {
}
