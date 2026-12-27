package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models;

/**
 * Ubicación de un centro según RENAP. Conserva los nombres para que otros servicios no tengan
 * que consultarlos.
 */
public record Territorio(
        String departamento,
        String nombreDepartamento,
        String municipio,
        String nombreMunicipio) {
}
