package com.luisbaquiax.adminelectoralservice.modules.renap.infrastructure.http;

import java.time.LocalDate;
import java.util.List;

/** Respuesta de {@code QUERY /v1/citizens}; solo los campos que usa el sistema. */
record CitizenPage(List<Citizen> content) {

    record Citizen(
            String cui,
            String firstNames,
            String lastNames,
            LocalDate birthDate,
            String departmentCode,
            String municipalityCode,
            Boolean enabled) {

        boolean completo() {
            return cui != null
                    && firstNames != null
                    && lastNames != null
                    && birthDate != null
                    && departmentCode != null
                    && municipalityCode != null
                    && enabled != null;
        }
    }
}
