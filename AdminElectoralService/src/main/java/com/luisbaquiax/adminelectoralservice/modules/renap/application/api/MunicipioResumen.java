package com.luisbaquiax.adminelectoralservice.modules.renap.application.api;

/** Municipio del catálogo; los códigos conservan sus ceros iniciales. */
public record MunicipioResumen(
        String codigo,
        String nombre,
        String codigoDepartamento) {
}
