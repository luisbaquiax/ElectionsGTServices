package com.luisbaquiax.votingservice.modules.voting.usecases.consultarparticipacion.http;

import jakarta.validation.constraints.Pattern;

/** Sin nivel, usa el del filtro más específico; sin filtros, NACIONAL. */
record ConsultarParticipacionRequest(
        @Pattern(
                regexp = "NACIONAL|DEPARTAMENTAL|MUNICIPAL",
                message = "Use NACIONAL, DEPARTAMENTAL o MUNICIPAL.")
        String nivel,
        @Pattern(regexp = "[0-9]{2}", message = "El departamento debe tener 2 dígitos.")
        String departamento,
        @Pattern(regexp = "[0-9]{4}", message = "El municipio debe tener 4 dígitos.")
        String municipio) {
}
