package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.listaraprobados.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Partido;

/** Lo público de un partido: sin CUI, teléfono ni documentos. */
public record ListarPartidosAprobadosResult(
        long id,
        String nombre,
        String siglas,
        long logotipoId) {

    static ListarPartidosAprobadosResult desde(Partido partido) {
        return new ListarPartidosAprobadosResult(
                partido.id(),
                partido.nombre(),
                partido.siglas(),
                partido.logotipoId());
    }
}
