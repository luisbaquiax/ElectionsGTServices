package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.listarsolicitudes.http;

import jakarta.validation.constraints.Pattern;

/** Sin estado, lista todas. */
record ListarSolicitudesPartidoRequest(
        @Pattern(
                regexp = "PENDIENTE|OBSERVADO|RECHAZADO|APROBADO",
                message = "Use PENDIENTE, OBSERVADO, RECHAZADO o APROBADO.")
        String estado) {
}
