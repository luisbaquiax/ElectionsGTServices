package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.centro.modificar.application;

/** @param codigo código del centro, que no cambia */
public record ModificarCentroCommand(
        String eleccion,
        String codigo,
        String nombre,
        String direccion,
        String departamento,
        String municipio) {
}
