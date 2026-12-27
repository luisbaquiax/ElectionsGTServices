package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.reserva.reservar.http;

import java.time.Instant;

record ReservarLugarResponse(
        long mesaId,
        String mesa,
        String centro,
        String nombreCentro,
        String direccion,
        Instant reservadaEn) {
}
