package com.luisbaquiax.votingservice.modules.voting.usecases.consultarparticipacion.application;

import com.luisbaquiax.votingservice.modules.voting.domain.models.Nivel;
import com.luisbaquiax.votingservice.modules.voting.domain.models.ParticipacionAmbito;

import java.math.BigDecimal;

/** Participación de un ámbito; departamento y municipio son nulos donde no aplican. */
public record ConsultarParticipacionResult(
        Nivel nivel,
        String departamento,
        String municipio,
        long empadronados,
        long papeletas,
        BigDecimal porcentajeParticipacion,
        long abstencion,
        BigDecimal porcentajeAbstencion) {

    static ConsultarParticipacionResult desde(ParticipacionAmbito ambito) {
        return new ConsultarParticipacionResult(
                ambito.nivel(),
                ambito.departamento(),
                ambito.municipio(),
                ambito.empadronados(),
                ambito.papeletas(),
                ambito.porcentajeParticipacion(),
                ambito.abstencion(),
                ambito.porcentajeAbstencion());
    }
}
