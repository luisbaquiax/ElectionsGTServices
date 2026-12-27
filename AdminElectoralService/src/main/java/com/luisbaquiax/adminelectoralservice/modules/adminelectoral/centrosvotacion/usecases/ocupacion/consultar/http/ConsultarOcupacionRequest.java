package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.ocupacion.consultar.http;

import jakarta.validation.constraints.Pattern;

/** Sin nivel, agrupa por departamento. */
record ConsultarOcupacionRequest(
        @Pattern(
                regexp = "DEPARTAMENTO|MUNICIPIO|CENTRO|MESA",
                message = "Use DEPARTAMENTO, MUNICIPIO, CENTRO o MESA.")
        String nivel,

        @Pattern(regexp = "[0-9]{2}", message = "El departamento debe tener 2 dígitos.")
        String departamento,

        @Pattern(regexp = "[0-9]{4}", message = "El municipio debe tener 4 dígitos.")
        String municipio,

        @Pattern(
                regexp = "[A-Z0-9-]{1,30}",
                message = "Use de 1 a 30 mayúsculas, números o guiones.")
        String centro) {
}
