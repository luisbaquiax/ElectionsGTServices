package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.centro.crear.application;

public record CrearCentroCommand(
        String eleccion,
        String codigo,
        String nombre,
        String direccion,
        String departamento,
        String municipio) {
}
