package com.luisbaquiax.padronservice.modules.padron.usecases.consultar.application;

import com.luisbaquiax.padronservice.modules.padron.domain.models.Empadronamiento;
import com.luisbaquiax.padronservice.modules.padron.domain.models.MesaReservada;

import java.time.Instant;

/** Empadronamiento del ciudadano. */
public record ConsultarEmpadronamientoResult(
        String municipio,
        String centro,
        String nombreCentro,
        String direccion,
        String mesa,
        Instant registradoEn) {

    static ConsultarEmpadronamientoResult desde(Empadronamiento empadronamiento) {
        MesaReservada mesa = empadronamiento.mesa();
        return new ConsultarEmpadronamientoResult(
                empadronamiento.municipio(),
                mesa.centro(),
                mesa.nombreCentro(),
                mesa.direccion(),
                mesa.mesa(),
                empadronamiento.registradoEn());
    }
}
