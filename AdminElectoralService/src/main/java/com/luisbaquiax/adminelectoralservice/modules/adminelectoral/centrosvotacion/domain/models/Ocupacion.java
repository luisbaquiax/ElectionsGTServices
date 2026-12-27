package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models;

/** Suma de las mesas de un ámbito. Los datos más detallados que su nivel son nulos. */
public record Ocupacion(
        String departamento,
        String municipio,
        String centro,
        String nombreCentro,
        String mesa,
        long capacidad,
        long ocupados) {

    public long disponibles() {
        return capacidad - ocupados;
    }
}
