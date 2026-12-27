package com.luisbaquiax.padronservice.modules.padron.usecases.listar.http;

import java.time.OffsetDateTime;

/** Datos individuales del padrón: solo para el administrador. */
record ListarPadronResponse(
        String cui,
        String departamento,
        String municipio,
        String centro,
        String mesa,
        OffsetDateTime registradoEn) {
}
