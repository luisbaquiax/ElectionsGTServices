package com.luisbaquiax.padronservice.modules.padron.infrastructure.http;

/** Cuerpo de {@code PUT /internal/reservas/{sagaId}}. */
record ReservaRequest(long eleccionId, String municipio) {
}
