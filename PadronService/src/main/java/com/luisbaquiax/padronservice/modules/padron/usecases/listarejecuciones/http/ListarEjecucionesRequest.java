package com.luisbaquiax.padronservice.modules.padron.usecases.listarejecuciones.http;

import jakarta.validation.constraints.Pattern;

record ListarEjecucionesRequest(
        @Pattern(
                regexp = "INICIADA|COMPENSANDO|COMPLETADA|COMPENSADA|FALLIDA",
                message = "Use INICIADA, COMPENSANDO, COMPLETADA, COMPENSADA o FALLIDA.")
        String estado) {
}
