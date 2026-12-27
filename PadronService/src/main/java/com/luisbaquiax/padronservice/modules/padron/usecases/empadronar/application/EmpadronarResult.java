package com.luisbaquiax.padronservice.modules.padron.usecases.empadronar.application;

import com.luisbaquiax.padronservice.modules.padron.domain.models.Empadronamiento;
import com.luisbaquiax.padronservice.modules.padron.domain.models.MesaReservada;

import java.time.Instant;

/** Empadronamiento recién registrado. */
public record EmpadronarResult(
        String municipio,
        String centro,
        String nombreCentro,
        String direccion,
        String mesa,
        Instant registradoEn) {

    static EmpadronarResult desde(Empadronamiento empadronamiento) {
        MesaReservada mesa = empadronamiento.mesa();
        return new EmpadronarResult(
                empadronamiento.municipio(),
                mesa.centro(),
                mesa.nombreCentro(),
                mesa.direccion(),
                mesa.mesa(),
                empadronamiento.registradoEn());
    }
}
