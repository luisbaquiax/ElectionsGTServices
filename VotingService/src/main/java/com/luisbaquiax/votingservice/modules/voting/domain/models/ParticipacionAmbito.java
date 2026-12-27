package com.luisbaquiax.votingservice.modules.voting.domain.models;

import java.math.BigDecimal;

/**
 * Participación de un ámbito.
 *
 * @param departamento nulo en NACIONAL
 * @param municipio    nulo salvo en MUNICIPAL
 */
public record ParticipacionAmbito(
        Nivel nivel,
        String departamento,
        String municipio,
        long empadronados,
        long papeletas) {

    public ParticipacionAmbito sumar(long otrosEmpadronados, long otrasPapeletas) {
        return new ParticipacionAmbito(
                nivel,
                departamento,
                municipio,
                empadronados + otrosEmpadronados,
                papeletas + otrasPapeletas);
    }

    public BigDecimal porcentajeParticipacion() {
        return Porcentaje.de(papeletas, empadronados);
    }

    public long abstencion() {
        return empadronados - papeletas;
    }

    /** Complemento de la participación, para que ambos sumen 100. */
    public BigDecimal porcentajeAbstencion() {
        return empadronados == 0
                ? Porcentaje.CERO
                : Porcentaje.CIEN.subtract(porcentajeParticipacion());
    }
}
