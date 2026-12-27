package com.luisbaquiax.padronservice.modules.padron.usecases.listar.application;

import com.luisbaquiax.padronservice.modules.padron.domain.models.Empadronamiento;

import java.time.Instant;

/** Datos individuales del padrón: solo para el administrador. */
public record ListarPadronResult(
        String cui,
        String departamento,
        String municipio,
        String centro,
        String mesa,
        Instant registradoEn) {

    static ListarPadronResult desde(Empadronamiento empadronamiento) {
        return new ListarPadronResult(
                empadronamiento.ciudadano().valor(),
                empadronamiento.departamento(),
                empadronamiento.municipio(),
                empadronamiento.mesa().centro(),
                empadronamiento.mesa().mesa(),
                empadronamiento.registradoEn());
    }
}
