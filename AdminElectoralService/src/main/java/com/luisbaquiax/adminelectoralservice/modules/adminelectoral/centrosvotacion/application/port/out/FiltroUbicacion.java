package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.application.port.out;

/** Códigos por los que se filtra. Un valor nulo no filtra. */
public record FiltroUbicacion(
        String departamento,
        String municipio,
        String centro,
        String mesa) {
}
