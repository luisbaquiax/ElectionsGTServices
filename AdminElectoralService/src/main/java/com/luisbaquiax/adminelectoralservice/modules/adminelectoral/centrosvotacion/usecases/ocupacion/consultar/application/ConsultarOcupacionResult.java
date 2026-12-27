package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.ocupacion.consultar.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Ocupacion;

/** Suma de las mesas de un ámbito. Los datos más detallados que el nivel son nulos. */
public record ConsultarOcupacionResult(
        String departamento,
        String municipio,
        String centro,
        String nombreCentro,
        String mesa,
        long capacidad,
        long ocupados,
        long disponibles) {

    static ConsultarOcupacionResult desde(Ocupacion ocupacion) {
        return new ConsultarOcupacionResult(
                ocupacion.departamento(),
                ocupacion.municipio(),
                ocupacion.centro(),
                ocupacion.nombreCentro(),
                ocupacion.mesa(),
                ocupacion.capacidad(),
                ocupacion.ocupados(),
                ocupacion.disponibles());
    }
}
