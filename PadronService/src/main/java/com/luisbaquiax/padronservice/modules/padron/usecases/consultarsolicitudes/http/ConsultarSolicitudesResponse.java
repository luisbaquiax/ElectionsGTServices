package com.luisbaquiax.padronservice.modules.padron.usecases.consultarsolicitudes.http;

import java.time.OffsetDateTime;
import java.util.UUID;

/** Las fechas van en hora de Guatemala. */
record ConsultarSolicitudesResponse(
        UUID id,
        String estado,
        String paso,
        String codigo,
        String motivo,
        OffsetDateTime iniciadaEn,
        OffsetDateTime finalizadaEn) {
}
